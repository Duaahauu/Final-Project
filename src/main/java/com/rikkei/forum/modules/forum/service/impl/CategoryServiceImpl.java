package com.rikkei.forum.modules.forum.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.forum.dto.request.CategoryRequest;
import com.rikkei.forum.modules.forum.dto.response.CategoryResponse;
import com.rikkei.forum.modules.forum.model.entity.Category;
import com.rikkei.forum.modules.forum.repository.CategoryRepository;
import com.rikkei.forum.modules.forum.service.ICategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements ICategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAllByOrderBySortOrderAsc()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Integer id) {
        log.info("Đang lấy danh mục theo id={}", id);
        Category category = categoryRepository.findById(id).orElseThrow(() -> {
            log.warn("Không tìm thấy danh mục id={}", id);
            return new ApiException(ErrorCode.FORUM_CATEGORY_NOT_FOUND);
        });
        return toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        log.info("Tạo danh mục name={}, slug={}", request.getName(), request.getSlug());
        if (categoryRepository.existsBySlug(request.getSlug())) throw new ApiException(ErrorCode.FORUM_CATEGORY_SLUG_EXISTS);

        Category category = Category.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .description(request.getDescription())
                .iconUrl(request.getIconUrl())
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() > 0 : true)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        category = categoryRepository.save(category);
        log.info("Đã tạo danh mục id={}", category.getId());
        return toResponse(category);
    }

    @Override
    @Transactional
    public void deleteCategory(Integer id) {
        log.info("Xóa danh mục id={}", id);
        if (!categoryRepository.existsById(id)) throw new ApiException(ErrorCode.FORUM_CATEGORY_NOT_FOUND);
        categoryRepository.deleteById(id);
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId() != null ? category.getId().intValue() : null)
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .iconUrl(category.getIconUrl())
                .sortOrder(category.getSortOrder() != null && category.getSortOrder() ? 1 : 0)
                .isActive(category.getIsActive())
                .createdAt(category.getCreatedAt())
                .build();
    }
}
