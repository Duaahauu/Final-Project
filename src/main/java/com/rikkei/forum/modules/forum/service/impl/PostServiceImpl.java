package com.rikkei.forum.modules.forum.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.common.enums.PostStatus;
import com.rikkei.forum.modules.forum.dto.request.PostRequest;
import com.rikkei.forum.modules.forum.dto.response.PostResponse;
import com.rikkei.forum.modules.forum.model.entity.Post;
import com.rikkei.forum.modules.forum.model.entity.SubForum;
import com.rikkei.forum.modules.forum.repository.PostRepository;
import com.rikkei.forum.modules.forum.repository.SubForumRepository;
import com.rikkei.forum.modules.forum.service.IPostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
        log.info("Đang tìm tất cả Bài đăng theo chuyên mục ID: {}", subForumId);
        List<PostResponse> responses = postRepository.findActivePostsBySubForumId(subForumId)
                .stream()
                .map(this::toResponse)
                .toList();
        log.info("Đã truy xuất {} Bài đăng của chuyên mục ID: {}", responses.size(), subForumId);
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public PostResponse getPostById(Long id) {
        log.info("Đang lấy bài đăng với ID: {}", id);
        Post post = postRepository.findByIdWithSubForum(id)
                .orElseThrow(() -> {
                    log.info("Không tìm thấy bài đăng với ID: {}", id);
                    return new ApiException(ErrorCode.FORUM_POST_NOT_FOUND);
                });
        if (post.getDeletedAt() != null) {
            log.info("Bài đăng ID: {} đã bị xóa. Thời gian: {}", id, post.getDeletedAt());
            throw new ApiException(ErrorCode.FORUM_POST_NOT_FOUND);
        }
        return toResponse(post);
    }

    @Override
    @Transactional
    public PostResponse createPost(PostRequest request) {
        log.info("=== createPost START === subForumId={}, authorId={}, title={}",
                request.getSubForumId(), request.getAuthorId(), request.getTitle());

        SubForum subForum = subForumRepository.findById(request.getSubForumId())
                .orElseThrow(() -> {
                    log.error("=== SubForum NOT FOUND with id={} ===", request.getSubForumId());
                    return new ApiException(ErrorCode.FORUM_SUBFORUM_NOT_FOUND);
                });

        log.info("=== Found SubForum: id={}, name={} ===", subForum.getId(), subForum.getName());

        PostStatus status = PostStatus.PENDING;
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            try {
                status = PostStatus.valueOf(request.getStatus().toUpperCase());
            } catch (IllegalArgumentException e) {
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

        log.info("=== Before save ===");
        post = postRepository.save(post);
        log.info("=== After save: post id={} ===", post.getId());

        return toResponse(post);
    }

    @Override
    @Transactional
    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.FORUM_POST_NOT_FOUND));
        post.setDeletedAt(LocalDateTime.now());
        postRepository.save(post);
    }

    private PostResponse toResponse(Post post) {
        return PostResponse.builder()
                .id(post.getId())
                .subForumId(post.getSubForum().getId())
                .subForumName(post.getSubForum().getName())
                .authorId(post.getAuthorId())
                .title(post.getTitle())
                .content(post.getContent())
                .status(post.getStatus().name())
                .viewCount(post.getViewCount())
                .commentCount(post.getCommentCount())
                .shareCount(post.getShareCount())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
}
