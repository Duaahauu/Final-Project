package com.rikkei.forum.modules.forum.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.common.enums.PostStatus;
import com.rikkei.forum.modules.forum.dto.request.PostFilterRequest;
import com.rikkei.forum.modules.forum.dto.request.PostRequest;
import com.rikkei.forum.modules.forum.dto.request.PostUpdateRequest;
import com.rikkei.forum.modules.forum.dto.response.PostResponse;
import com.rikkei.forum.modules.forum.model.entity.Post;
import com.rikkei.forum.modules.forum.model.entity.SubForum;
import com.rikkei.forum.modules.forum.model.entity.UploadedFile;
import com.rikkei.forum.modules.forum.repository.PostRepository;
import com.rikkei.forum.modules.forum.repository.PostSpecification;
import com.rikkei.forum.modules.forum.repository.SubForumRepository;
import com.rikkei.forum.modules.forum.repository.UploadedFileRepository;
import com.rikkei.forum.modules.forum.service.service.IPostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements IPostService {

    private final PostRepository postRepository;
    private final SubForumRepository subForumRepository;
    private final UploadedFileRepository uploadedFileRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> getAllPosts(Pageable pageable) {
        log.info("Đang lấy dữ liệu của tất cả Bài đăng. page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<PostResponse> page = postRepository.findAllActivePosts(pageable).map(this::toResponse);
        log.info("Đã truy xuất {} bài đăng (tổng: {})", page.getNumberOfElements(), page.getTotalElements());
        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> getPostsBySubForumId(Long subForumId, Pageable pageable) {
        log.info("Đang lấy danh sách bài đăng theo chuyên mục con: subForumId={}, page={}, size={}", subForumId, pageable.getPageNumber(), pageable.getPageSize());
        Page<PostResponse> page = postRepository.findActivePostsBySubForumId(subForumId, pageable).map(this::toResponse);
        log.info("Đã lấy {} bài đăng theo chuyên mục con: subForumId={}", page.getTotalElements(), subForumId);
        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> filterPosts(PostFilterRequest filter, Pageable pageable) {
        log.info("Đang filter bài đăng: content={}, status={}, authorId={}, subForumId={}",
                filter.getContent(), filter.getStatus(), filter.getAuthorId(), filter.getSubForumId());
        Page<PostResponse> page = postRepository.findAll(PostSpecification.filter(filter), pageable)
                .map(this::toResponse);
        log.info("Filter trả về {} bài đăng (tổng: {})", page.getNumberOfElements(), page.getTotalElements());
        return page;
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
        if (post.getStatus() == PostStatus.HIDDEN || post.getDeletedAt() != null) {
            log.warn("Bài đăng đã bị ẩn: id={}, status={}, deletedAt={}", id, post.getStatus(), post.getDeletedAt());
            throw new ApiException(ErrorCode.FORUM_POST_DELETED);
        }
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

        attachUploadsToPost(post.getId(), request.getAuthorId(), request.getUploadIds());

        return toResponse(post);
    }

    @Override
    @Transactional
    public PostResponse updatePost(Long id, Long requesterId, boolean canEditAny, PostUpdateRequest request) {
        log.info("Đang cập nhật bài đăng: id={}, requesterId={}, canEditAny={}", id, requesterId, canEditAny);
        Post post = postRepository.findByIdWithSubForum(id).orElseThrow(() -> {
            log.warn("Cập nhật bài đăng thất bại do không tìm thấy: id={}", id);
            return new ApiException(ErrorCode.FORUM_POST_NOT_FOUND);
        });
        if (post.getStatus() == PostStatus.HIDDEN || post.getDeletedAt() != null) {
            log.warn("Bài đăng đã bị ẩn: id={}, status={}, deletedAt={}", id, post.getStatus(), post.getDeletedAt());
            throw new ApiException(ErrorCode.FORUM_POST_DELETED);
        }

        boolean hasEditPermission = (requesterId != null && requesterId.equals(post.getAuthorId())) || canEditAny;
        if (!hasEditPermission) {
            log.warn("Từ chối cập nhật bài đăng do không đủ quyền: postId={}, requesterId={}", id, requesterId);
            throw new AccessDeniedException("FORBIDDEN");
        }

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setTags(request.getTags());
        postRepository.save(post);

        syncUploadsForPost(post.getId(), post.getAuthorId(), request.getUploadIds());

        return toResponse(post);
    }

    @Override
    @Transactional
    public void deletePost(Long id, Long requesterId, boolean canDeleteAny) {
        log.info("Đang xóa bài đăng: id={}, requesterId={}, canDeleteAny={}", id, requesterId, canDeleteAny);
        Post post = postRepository.findById(id).orElseThrow(() -> {
            log.warn("Xóa bài đăng thất bại do không tìm thấy: id={}", id);
            return new ApiException(ErrorCode.FORUM_POST_NOT_FOUND);
        });
        boolean hasDeletePermission = (requesterId != null && (requesterId.equals(post.getAuthorId())) || canDeleteAny);
        if (!hasDeletePermission) {
            log.warn("Từ chối xóa bài đăng do không đủ quyền: postId={}, requesterId={}", id, requesterId);
            throw new AccessDeniedException("FORBIDDEN");
        }
        post.setStatus(PostStatus.HIDDEN);
        postRepository.save(post);
        log.info("Đã ẩn bài đăng thành công: id={}", id);
    }

    private PostResponse toResponse(Post post) {
        List<String> attachmentUrls = uploadedFileRepository.findByPostIdOrderByCreatedAtDesc(post.getId())
                .stream()
                .map(UploadedFile::getUrl)
                .toList();

        return PostResponse.builder()
                .id(post.getId())
                .subForumId(post.getSubForum().getId())
                .subForumName(post.getSubForum().getName())
                .authorId(post.getAuthorId())
                .title(post.getTitle())
                .content(post.getContent())
                .tags(post.getTags())
                .status(post.getStatus().name())
                .viewCount(post.getViewCount())
                .commentCount(post.getCommentCount())
                .shareCount(post.getShareCount())
                .attachmentUrls(attachmentUrls)
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }

    private void attachUploadsToPost(Long postId, Long authorId, List<Long> uploadIds) {
        if (uploadIds == null || uploadIds.isEmpty()) {
            return;
        }
        List<Long> distinctIds = uploadIds.stream().distinct().toList();
        if (distinctIds.size() > 5) {
            throw new ApiException(ErrorCode.FORUM_POST_ATTACHMENTS_EXCEEDED);
        }
        List<UploadedFile> uploadedFiles = uploadedFileRepository.findByIdInAndUploaderIdAndPostIdIsNull(distinctIds, authorId);
        if (uploadedFiles.size() != distinctIds.size()) {
            throw new ApiException(ErrorCode.FORUM_UPLOAD_NOT_FOUND);
        }
        uploadedFiles.forEach(f -> f.setPostId(postId));
        uploadedFileRepository.saveAll(uploadedFiles);
    }

    private void syncUploadsForPost(Long postId, Long authorId, List<Long> uploadIds) {
        if (uploadIds == null) {
            return;
        }
        List<Long> distinctIds = uploadIds.stream().distinct().toList();
        if (distinctIds.size() > 5) {
            throw new ApiException(ErrorCode.FORUM_POST_ATTACHMENTS_EXCEEDED);
        }

        List<UploadedFile> existing = uploadedFileRepository.findByPostIdOrderByCreatedAtDesc(postId);
        List<Long> existingIds = existing.stream().map(UploadedFile::getId).toList();

        existing.stream()
                .filter(f -> !distinctIds.contains(f.getId()))
                .forEach(f -> f.setPostId(null));

        List<Long> toAddIds = distinctIds.stream()
                .filter(id -> !existingIds.contains(id))
                .toList();
        if (!toAddIds.isEmpty()) {
            List<UploadedFile> toAdd = uploadedFileRepository.findByIdInAndUploaderIdAndPostIdIsNull(toAddIds, authorId);
            if (toAdd.size() != toAddIds.size()) {
                throw new ApiException(ErrorCode.FORUM_UPLOAD_NOT_FOUND);
            }
            toAdd.forEach(f -> f.setPostId(postId));
            uploadedFileRepository.saveAll(toAdd);
        }
        uploadedFileRepository.saveAll(existing);
    }
}
