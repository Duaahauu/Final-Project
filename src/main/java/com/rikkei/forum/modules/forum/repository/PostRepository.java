package com.rikkei.forum.modules.forum.repository;

import com.rikkei.forum.modules.forum.model.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long>, JpaSpecificationExecutor<Post> {

    @EntityGraph(attributePaths = {"subForum", "subForum.category"})
    Page<Post> findAll(Specification<Post> spec, Pageable pageable);

    @Query("SELECT p FROM Post p JOIN FETCH p.subForum sf JOIN FETCH sf.category " +
           "WHERE p.deletedAt IS NULL AND p.status <> com.rikkei.forum.common.enums.PostStatus.HIDDEN")
    Page<Post> findAllActivePosts(Pageable pageable);

    @Query(value = "SELECT p FROM Post p JOIN FETCH p.subForum sf JOIN FETCH sf.category " +
           "WHERE sf.id = :subForumId AND p.deletedAt IS NULL AND p.status <> com.rikkei.forum.common.enums.PostStatus.HIDDEN",
           countQuery = "SELECT COUNT(p) FROM Post p WHERE p.subForum.id = :subForumId AND p.deletedAt IS NULL AND p.status <> com.rikkei.forum.common.enums.PostStatus.HIDDEN")
    Page<Post> findActivePostsBySubForumId(@Param("subForumId") Long subForumId, Pageable pageable);

    @Query("SELECT p FROM Post p JOIN FETCH p.subForum sf JOIN FETCH sf.category " +
           "WHERE p.id = :id")
    Optional<Post> findByIdWithSubForum(@Param("id") Long id);
}
