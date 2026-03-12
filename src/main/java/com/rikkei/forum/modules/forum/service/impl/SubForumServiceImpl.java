package com.rikkei.forum.modules.forum.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.forum.dto.request.SubForumRequest;
import com.rikkei.forum.modules.forum.dto.response.SubForumResponse;
import com.rikkei.forum.modules.forum.model.entity.Category;
import com.rikkei.forum.modules.forum.model.entity.SubForum;
import com.rikkei.forum.modules.forum.repository.CategoryRepository;
import com.rikkei.forum.modules.forum.repository.SubForumRepository;
import com.rikkei.forum.modules.forum.service.ISubForumService;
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
        return subForumRepository.findAllWithCategory()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubForumResponse> getSubForumsByCategoryId(Integer categoryId) {
        return subForumRepository.findByCategoryIdOrderBySortOrderAsc(categoryId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SubForumResponse getSubForumById(Integer id) {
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
        log.info("Tạo sub-forum name={}, slug={}, categoryId={}", request.getName(), request.getSlug(), request.getCategoryId());
        Category category = categoryRepository.findById(request.getCategoryId()).orElseThrow(() -> new ApiException(ErrorCode.FORUM_CATEGORY_NOT_FOUND));

        if (subForumRepository.existsBySlug(request.getSlug())) throw new ApiException(ErrorCode.FORUM_SUBFORUM_SLUG_EXISTS);

        SubForum subForum = SubForum.builder()
                .category(category)
                .name(request.getName())
                .slug(request.getSlug())
                .description(request.getDescription())
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() > 0 : true)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        subForum = subForumRepository.save(subForum);
        log.info("Đã tạo sub-forum id={}", subForum.getId());
        return toResponse(subForum);
    }

    @Override
    @Transactional
    public void deleteSubForum(Integer id) {
        log.info("Xóa sub-forum id={}", id);
        if (!subForumRepository.existsById(id)) throw new ApiException(ErrorCode.FORUM_SUBFORUM_NOT_FOUND);
        subForumRepository.deleteById(id);
    }

    private SubForumResponse toResponse(SubForum subForum) {
        return SubForumResponse.builder()
                .id(subForum.getId())
                .categoryId(subForum.getCategory().getId() != null ? subForum.getCategory().getId().intValue() : null)
                .categoryName(subForum.getCategory().getName())
                .name(subForum.getName())
                .slug(subForum.getSlug())
                .description(subForum.getDescription())
                .sortOrder(subForum.getSortOrder() != null && subForum.getSortOrder() ? 1 : 0)
                .isActive(subForum.getIsActive())
                .createdAt(subForum.getCreatedAt())
                .build();
    }
}
