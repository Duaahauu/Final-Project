package com.rikkei.forum.modules.forum.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.forum.dto.request.CategoryRequest;
import com.rikkei.forum.modules.forum.dto.response.CategoryResponse;
import com.rikkei.forum.modules.forum.model.entity.Category;
import com.rikkei.forum.modules.forum.repository.CategoryRepository;
import com.rikkei.forum.modules.forum.service.service.ICategoryService;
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
        log.info("Đang lấy danh sách tất cả danh mục");
        List<CategoryResponse> responses = categoryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        log.info("Đã lấy {} danh mục", responses.size());
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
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
        log.info("Đang tạo danh mục: name={}, slug={}", request.getName(), request.getSlug());
        if (categoryRepository.existsBySlug(request.getSlug())) {
            log.warn("Tạo danh mục thất bại do slug đã tồn tại: {}", request.getSlug());
            throw new ApiException(ErrorCode.FORUM_CATEGORY_DELETED);
        }

        Category category = Category.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .description(request.getDescription())
                .iconUrl(request.getIconUrl())
                .build();

        category = categoryRepository.save(category);
        log.info("Đã tạo danh mục thành công: id={}", category.getId());
        return toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        if (categoryRepository.existsBySlug(request.getSlug())) {
            log.warn("Slug: {} đã được gán vào 1 chuyên mục khác", request.getSlug());
            throw new ApiException(ErrorCode.FORUM_CATEGORY_SLUG_EXISTS);
        }

        Category category = categoryRepository.findById(id).orElseThrow(() -> {
            log.warn("Không tìm thấy danh mục id={}", id);
            return new ApiException(ErrorCode.FORUM_CATEGORY_NOT_FOUND);
        });

        Category updated = Category
                .builder()
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .iconUrl(category.getIconUrl())
                .build();

        return toResponse(categoryRepository.save(updated));
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        log.info("Đang xóa danh mục: id={}", id);
        if (!categoryRepository.existsById(id)) {
            log.warn("Xóa danh mục thất bại do không tìm thấy: id={}", id);
            throw new ApiException(ErrorCode.FORUM_CATEGORY_NOT_FOUND);
        }
        categoryRepository.deleteById(id);
        log.info("Đã xóa danh mục thành công: id={}", id);
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .createdAt(category.getCreatedAt())
                .build();
    }
}
