package com.rikkei.forum.modules.forum.service.impl;

import com.rikkei.forum.modules.forum.dto.request.SubForumRequest;
import com.rikkei.forum.modules.forum.dto.response.SubForumResponse;
import com.rikkei.forum.modules.forum.model.entity.Category;
import com.rikkei.forum.modules.forum.model.entity.SubForum;
import com.rikkei.forum.modules.forum.repository.CategoryRepository;
import com.rikkei.forum.modules.forum.repository.SubForumRepository;
import com.rikkei.forum.modules.forum.service.ISubForumService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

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
        SubForum subForum = subForumRepository.findByIdWithCategory(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sub-forum với id: " + id));
        return toResponse(subForum);
    }

    @Override
    @Transactional
    public SubForumResponse createSubForum(SubForumRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy category với id: " + request.getCategoryId()));

        if (subForumRepository.existsBySlug(request.getSlug())) {
            throw new IllegalArgumentException("Slug đã tồn tại: " + request.getSlug());
        }

        SubForum subForum = SubForum.builder()
                .category(category)
                .name(request.getName())
                .slug(request.getSlug())
                .description(request.getDescription())
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        subForum = subForumRepository.save(subForum);
        return toResponse(subForum);
    }

    @Override
    @Transactional
    public void deleteSubForum(Integer id) {
        if (!subForumRepository.existsById(id)) {
            throw new EntityNotFoundException("Không tìm thấy sub-forum với id: " + id);
        }
        subForumRepository.deleteById(id);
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
