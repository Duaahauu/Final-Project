package com.rikkei.forum.modules.forum.service;

import com.rikkei.forum.modules.forum.dto.request.CategoryRequest;
import com.rikkei.forum.modules.forum.dto.response.CategoryResponse;

import java.util.List;

public interface ICategoryService {
    List<CategoryResponse> getAllCategories();
    CategoryResponse getCategoryById(Integer id);
    CategoryResponse createCategory(CategoryRequest request);
    void deleteCategory(Integer id);
}
