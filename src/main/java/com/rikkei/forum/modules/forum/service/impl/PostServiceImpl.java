package com.rikkei.forum.modules.forum.service.impl;

import com.rikkei.forum.config.properties.UploadProperties;
import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.common.enums.PostStatus;
import com.rikkei.forum.modules.forum.dto.request.PostRequest;
import com.rikkei.forum.modules.forum.dto.response.PostResponse;
import com.rikkei.forum.modules.forum.model.entity.Post;
import com.rikkei.forum.modules.forum.model.entity.SubForum;
import com.rikkei.forum.modules.forum.repository.PostRepository;
import com.rikkei.forum.modules.forum.repository.SubForumRepository;
import com.rikkei.forum.modules.forum.service.service.IPostService;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements IPostService {

    private final PostRepository postRepository;
    private final SubForumRepository subForumRepository;
    private final UploadProperties uploadProperties;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getAllPosts() {
        log.info("Đang lấy dữ liệu của tất cả Bài đăng.");
        List<Post> posts = postRepository.findAllActivePosts();
        log.info("Đã truy xuất {} bài đăng", posts.size());
        Map<Long, String> authorNames = loadAuthorNames(posts);
        return posts.stream()
                .map(p -> toResponse(p, authorNames.get(p.getAuthorId())))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getPostsBySubForumId(Long subForumId) {
        log.info("Đang lấy danh sách bài đăng theo chuyên mục con: subForumId={}", subForumId);
        List<Post> posts = postRepository.findActivePostsBySubForumId(subForumId);
        Map<Long, String> authorNames = loadAuthorNames(posts);
        List<PostResponse> responses = posts.stream()
                .map(p -> toResponse(p, authorNames.get(p.getAuthorId())))
                .toList();
        log.info("Đã lấy {} bài đăng theo chuyên mục con: subForumId={}", responses.size(), subForumId);
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public PostResponse getPostById(Long id) {
        log.info("Đang lấy bài đăng theo id={}", id);
        Post post = postRepository.findByIdWithSubForum(id)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy bài đăng theo id={}", id);
                    return new ApiException(ErrorCode.FORUM_POST_NOT_FOUND);
                });
        return toResponse(post, resolveAuthorName(post.getAuthorId()));
    }

    @Override
    @Transactional
    public PostResponse createPost(PostRequest request) {
        log.info("Đang tạo bài đăng: subForumId={}, authorId={}, title={}",
                request.getSubForumId(), request.getAuthorId(), request.getTitle());

        SubForum subForum = subForumRepository.findById(request.getSubForumId())
                .orElseThrow(() -> {
                    log.warn("Tạo bài đăng thất bại do không tìm thấy chuyên mục con: subForumId={}", request.getSubForumId());
                    return new ApiException(ErrorCode.FORUM_SUBFORUM_NOT_FOUND);
                });

        log.info("Đã tìm thấy chuyên mục con: id={}, name={}", subForum.getId(), subForum.getName());

        PostStatus status = PostStatus.PENDING;
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            try {
                status = PostStatus.valueOf(request.getStatus().toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Tạo bài đăng thất bại do trạng thái không hợp lệ: {}", request.getStatus());
                throw new ApiException(ErrorCode.FORUM_POST_INVALID_STATUS);
            }
        }

        List<String> attachments = normalizeAndValidateAttachments(request.getAttachments());

        Post post = Post.builder()
                .subForum(subForum)
                .authorId(request.getAuthorId() != null ? request.getAuthorId().longValue() : null)
                .title(request.getTitle())
                .content(request.getContent())
                .attachments(attachments)
                .status(status)
                .build();

        post = postRepository.save(post);
        log.info("Đã tạo bài đăng thành công: id={}", post.getId());

        return toResponse(post, resolveAuthorName(post.getAuthorId()));
    }

    @Override
    @Transactional
    public void deletePost(Long id, Long requesterId, boolean canDeleteAny) {
        log.info("Đang xóa mềm bài đăng: id={}, requesterId={}, canDeleteAny={}", id, requesterId, canDeleteAny);
        Post post = postRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> {
            log.warn("Xóa mềm bài đăng thất bại do không tìm thấy: id={}", id);
            return new ApiException(ErrorCode.FORUM_POST_NOT_FOUND);
        });
        boolean isAuthor = requesterId != null && requesterId.equals(post.getAuthorId());
        if (!isAuthor && !canDeleteAny) {
            log.warn("Từ chối xóa bài đăng do không đủ quyền: postId={}, requesterId={}", id, requesterId);
            throw new AccessDeniedException("FORBIDDEN");
        }
        post.setDeletedAt(LocalDateTime.now());
        postRepository.save(post);
        log.info("Đã xóa mềm bài đăng thành công: id={}", id);
    }

    private PostResponse toResponse(Post post, String authorName) {
        return PostResponse.builder()
                .id(post.getId())
                .subForumId(post.getSubForum().getId())
                .subForumName(post.getSubForum().getName())
                .authorId(post.getAuthorId())
                .authorName(authorName)
                .title(post.getTitle())
                .content(post.getContent())
                .attachments(post.getAttachments())
                .status(post.getStatus().name())
                .viewCount(post.getViewCount())
                .commentCount(post.getCommentCount())
                .shareCount(post.getShareCount())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }

    private Map<Long, String> loadAuthorNames(List<Post> posts) {
        Map<Long, String> map = new HashMap<>();
        if (posts == null || posts.isEmpty()) {
            return map;
        }
        List<Long> authorIds = posts.stream()
                .map(Post::getAuthorId)
                .distinct()
                .toList();
        List<User> users = userRepository.findAllById(authorIds);
        for (User u : users) {
            map.put(u.getId(), u.getFullName() != null && !u.getFullName().isBlank() ? u.getFullName() : u.getUsername());
        }
        return map;
    }

    private String resolveAuthorName(Long authorId) {
        if (authorId == null) {
            return null;
        }
        return userRepository.findById(authorId)
                .map(u -> u.getFullName() != null && !u.getFullName().isBlank() ? u.getFullName() : u.getUsername())
                .orElse(null);
    }

    private List<String> normalizeAndValidateAttachments(List<String> attachments) {
        if (attachments == null || attachments.isEmpty()) {
            return new ArrayList<>();
        }
        if (attachments.size() > uploadProperties.getMaxFilesPerPost()) {
            throw new ApiException(ErrorCode.FORUM_POST_ATTACHMENT_TOO_MANY);
        }

        String baseUrl = uploadProperties.getBaseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "/uploads";
        }
        if (!baseUrl.startsWith("/")) {
            baseUrl = "/" + baseUrl;
        }
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        Path baseDir = Path.of(uploadProperties.getDir()).toAbsolutePath().normalize();

        List<String> normalized = new ArrayList<>(attachments.size());
        for (String path : attachments) {
            if (path == null || path.isBlank()) {
                throw new ApiException(ErrorCode.FORUM_POST_ATTACHMENT_INVALID_PATH);
            }
            if (!path.startsWith(baseUrl + "/")) {
                throw new ApiException(ErrorCode.FORUM_POST_ATTACHMENT_INVALID_PATH);
            }

            String relative = path.substring((baseUrl + "/").length());
            Path resolved = baseDir.resolve(relative).normalize();
            if (!resolved.startsWith(baseDir)) {
                throw new ApiException(ErrorCode.FORUM_POST_ATTACHMENT_INVALID_PATH);
            }
            if (!Files.exists(resolved)) {
                throw new ApiException(ErrorCode.FORUM_POST_ATTACHMENT_NOT_FOUND);
            }

            normalized.add(path);
        }
        return normalized;
    }
}
