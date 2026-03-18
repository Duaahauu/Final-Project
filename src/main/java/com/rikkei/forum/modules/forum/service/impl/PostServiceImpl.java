package com.rikkei.forum.modules.forum.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.common.enums.PostStatus;
import com.rikkei.forum.modules.forum.dto.request.PostRequest;
import com.rikkei.forum.modules.forum.dto.request.PostUpdateRequest;
import com.rikkei.forum.modules.forum.dto.response.PostResponse;
import com.rikkei.forum.modules.forum.model.entity.Post;
import com.rikkei.forum.modules.forum.model.entity.SubForum;
import com.rikkei.forum.modules.forum.repository.PostRepository;
import com.rikkei.forum.modules.forum.repository.SubForumRepository;
import com.rikkei.forum.modules.forum.service.service.IPostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements IPostService {

    private final PostRepository postRepository;
    private final SubForumRepository subForumRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getAllPosts() {
        log.info("Đang lấy dữ liệu của tất cả Bài đăng.");
        List<Post> posts = postRepository.findAllActivePosts();
        log.info("Đã truy xuất {} bài đăng", posts.size());
        return posts.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getPostsBySubForumId(Long subForumId) {
        log.info("Đang lấy danh sách bài đăng theo chuyên mục con: subForumId={}", subForumId);
        List<PostResponse> responses = postRepository.findActivePostsBySubForumId(subForumId)
                .stream()
                .map(this::toResponse)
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
        return toResponse(post);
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

        Post post = Post.builder()
                .subForum(subForum)
                .authorId(request.getAuthorId() != null ? request.getAuthorId().longValue() : null)
                .title(request.getTitle())
                .content(request.getContent())
                .status(status)
                .build();

        post = postRepository.save(post);
        log.info("Đã tạo bài đăng thành công: id={}", post.getId());

        return toResponse(post);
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

    @Override
    @Transactional
    public PostResponse updatePost(Long id, PostUpdateRequest request, Long requesterId, boolean canEditAny) {
        log.info("Đang chỉnh sửa bài đăng: id={}, requesterId={}, canEditAny={}", id, requesterId, canEditAny);

        Post post = postRepository.findByIdWithSubForum(id)
                .orElseThrow(() -> {
                    log.warn("Chỉnh sửa bài đăng thất bại do không tìm thấy: id={}", id);
                    return new ApiException(ErrorCode.FORUM_POST_NOT_FOUND);
                });

        boolean isAuthor = requesterId != null && requesterId.equals(post.getAuthorId());
        if (!isAuthor && !canEditAny) {
            log.warn("Từ chối chỉnh sửa bài đăng do không đủ quyền: postId={}, requesterId={}", id, requesterId);
            throw new AccessDeniedException("FORBIDDEN");
        }

        post.setTitle(request.getTitle());
        if (request.getContent() != null) {
            post.setContent(request.getContent());
        }
        if (request.getTags() != null) {
            post.setTags(request.getTags());
        }
        if (request.getAttachmentUrls() != null) {
            post.setAttachmentUrls(request.getAttachmentUrls());
        }

        post = postRepository.save(post);
        log.info("Đã chỉnh sửa bài đăng thành công: id={}", id);
        return toResponse(post);
    }

    private PostResponse toResponse(Post post) {
        return PostResponse.builder()
                .id(post.getId())
                .subForumId(post.getSubForum().getId())
                .subForumName(post.getSubForum().getName())
                .authorId(post.getAuthorId())
                .title(post.getTitle())
                .content(post.getContent())
                .tags(post.getTags())
                .attachmentUrls(post.getAttachmentUrls())
                .status(post.getStatus().name())
                .viewCount(post.getViewCount())
                .commentCount(post.getCommentCount())
                .shareCount(post.getShareCount())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
}
