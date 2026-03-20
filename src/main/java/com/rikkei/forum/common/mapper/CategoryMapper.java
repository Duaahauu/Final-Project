package com.rikkei.forum.common.mapper;

import com.rikkei.forum.modules.forum.dto.request.CategoryRequest;
import com.rikkei.forum.modules.forum.model.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public Category updateCategory(Category existing, CategoryRequest request) {
        existing.setName(request.getName());
        existing.setDescription(request.getDescription());
        existing.setSlug(request.getSlug());
        existing.setIconUrl(request.getIconUrl());

        return existing;
    }
}
