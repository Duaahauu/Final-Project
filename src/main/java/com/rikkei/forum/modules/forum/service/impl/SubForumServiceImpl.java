package com.rikkei.forum.modules.forum.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.forum.dto.request.SubForumRequest;
import com.rikkei.forum.modules.forum.dto.response.SubForumResponse;
import com.rikkei.forum.modules.forum.model.entity.Category;
import com.rikkei.forum.modules.forum.model.entity.SubForum;
import com.rikkei.forum.modules.forum.repository.CategoryRepository;
import com.rikkei.forum.modules.forum.repository.SubForumRepository;
import com.rikkei.forum.modules.forum.service.service.ISubForumService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubForumServiceImpl implements ISubForumService {

    private final SubForumRepository subForumRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<SubForumResponse> getAllSubForums() {
        log.info("Đang lấy danh sách tất cả chuyên mục con");
        List<SubForumResponse> responses = subForumRepository.findAllWithCategory()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        log.info("Đã lấy {} chuyên mục con", responses.size());
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubForumResponse> getSubForumsByCategoryId(Long categoryId) {
        log.info("Đang lấy danh sách chuyên mục con theo danh mục: categoryId={}", categoryId);
        List<SubForumResponse> responses = subForumRepository.findByCategoryIdOrderBySortOrderAsc(categoryId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        log.info("Đã lấy {} chuyên mục con theo danh mục: categoryId={}", responses.size(), categoryId);
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public SubForumResponse getSubForumById(Long id) {
        log.info("Đang lấy sub-forum theo id={}", id);
        SubForum subForum = subForumRepository.findByIdWithCategory(id).orElseThrow(() -> {
            log.warn("Không tìm thấy sub-forum id={}", id);
            return new ApiException(ErrorCode.FORUM_SUBFORUM_NOT_FOUND);
        });
        return toResponse(subForum);
    }

    @Override
    @Transactional
    public SubForumResponse createSubForum(SubForumRequest request) {
        log.info("Đang tạo chuyên mục con: name={}, slug={}, categoryId={}", request.getName(), request.getSlug(), request.getCategoryId());
        Category category = categoryRepository.findById(request.getCategoryId()).orElseThrow(() -> {
            log.warn("Tạo chuyên mục con thất bại do không tìm thấy danh mục: categoryId={}", request.getCategoryId());
            return new ApiException(ErrorCode.FORUM_CATEGORY_NOT_FOUND);
        });

        if (subForumRepository.existsBySlug(request.getSlug())) {
            log.warn("Tạo chuyên mục con thất bại do slug đã tồn tại: {}", request.getSlug());
            throw new ApiException(ErrorCode.FORUM_SUBFORUM_SLUG_EXISTS);
        }

        SubForum subForum = SubForum.builder()
                .category(category)
                .name(request.getName())
                .slug(request.getSlug())
                .description(request.getDescription())
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : true)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        subForum = subForumRepository.save(subForum);
        log.info("Đã tạo chuyên mục con thành công: id={}", subForum.getId());
        return toResponse(subForum);
    }

    @Override
    @Transactional
    public void deleteSubForum(Long id) {
        log.info("Đang xóa chuyên mục con: id={}", id);
        if (!subForumRepository.existsById(id)) {
            log.warn("Xóa chuyên mục con thất bại do không tìm thấy: id={}", id);
            throw new ApiException(ErrorCode.FORUM_SUBFORUM_NOT_FOUND);
        }
        subForumRepository.deleteById(id);
        log.info("Đã xóa chuyên mục con thành công: id={}", id);
    }

    private SubForumResponse toResponse(SubForum subForum) {
        return SubForumResponse.builder()
                .id(subForum.getId())
                .categoryId(subForum.getCategory().getId())
                .categoryName(subForum.getCategory().getName())
                .name(subForum.getName())
                .slug(subForum.getSlug())
                .description(subForum.getDescription())
                .sortOrder(subForum.getSortOrder())
                .isActive(subForum.getIsActive())
                .createdAt(subForum.getCreatedAt())
                .build();
    }
}
