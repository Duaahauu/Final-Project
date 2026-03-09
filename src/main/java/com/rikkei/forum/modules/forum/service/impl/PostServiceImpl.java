package com.rikkei.forum.modules.forum.service.impl;

import com.rikkei.forum.common.enums.PostStatus;
import com.rikkei.forum.modules.forum.dto.request.PostRequest;
import com.rikkei.forum.modules.forum.dto.response.PostResponse;
import com.rikkei.forum.modules.forum.model.entity.Post;
import com.rikkei.forum.modules.forum.model.entity.SubForum;
import com.rikkei.forum.modules.forum.repository.PostRepository;
import com.rikkei.forum.modules.forum.repository.SubForumRepository;
import com.rikkei.forum.modules.forum.service.IPostService;
import jakarta.persistence.EntityNotFoundException;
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
        List<Post> posts = postRepository.findAllActivePosts();
        log.info("=== getAllPosts: found {} posts ===", posts.size());
        return posts.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getPostsBySubForumId(Integer subForumId) {
        return postRepository.findActivePostsBySubForumId(subForumId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PostResponse getPostById(Long id) {
        Post post = postRepository.findByIdWithSubForum(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bài viết với id: " + id));
        if (post.getDeletedAt() != null) {
            throw new EntityNotFoundException("Bài viết đã bị xóa");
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
                    return new EntityNotFoundException("Không tìm thấy sub-forum với id: " + request.getSubForumId());
                });

        log.info("=== Found SubForum: id={}, name={} ===", subForum.getId(), subForum.getName());

        PostStatus status = PostStatus.PENDING;
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            try {
                status = PostStatus.valueOf(request.getStatus().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Trạng thái không hợp lệ: " + request.getStatus());
            }
        }

        Post post = Post.builder()
                .subForum(subForum)
                .authorId(request.getAuthorId())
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
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bài viết với id: " + id));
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
