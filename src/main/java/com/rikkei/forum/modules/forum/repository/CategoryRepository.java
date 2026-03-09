package com.rikkei.forum.modules.forum.repository;

import com.rikkei.forum.modules.forum.model.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {
    List<Category> findAllByOrderBySortOrderAsc();
    boolean existsBySlug(String slug);
}
