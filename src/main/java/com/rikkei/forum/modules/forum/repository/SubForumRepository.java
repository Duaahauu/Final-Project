package com.rikkei.forum.modules.forum.repository;

import com.rikkei.forum.modules.forum.model.entity.SubForum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubForumRepository extends JpaRepository<SubForum, Integer> {

    @Query("SELECT sf FROM SubForum sf JOIN FETCH sf.category WHERE sf.category.id = :categoryId ORDER BY sf.sortOrder ASC")
    List<SubForum> findByCategoryIdOrderBySortOrderAsc(@Param("categoryId") Integer categoryId);

    @Query("SELECT sf FROM SubForum sf JOIN FETCH sf.category ORDER BY sf.sortOrder ASC")
    List<SubForum> findAllWithCategory();

    @Query("SELECT sf FROM SubForum sf JOIN FETCH sf.category WHERE sf.id = :id")
    Optional<SubForum> findByIdWithCategory(@Param("id") Integer id);

    boolean existsBySlug(String slug);
}
