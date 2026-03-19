package com.rikkei.forum.modules.forum.repository;

import com.rikkei.forum.modules.forum.model.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("SELECT p FROM Post p JOIN FETCH p.subForum sf JOIN FETCH sf.category " +
           "WHERE p.deletedAt IS NULL AND p.status <> com.rikkei.forum.common.enums.PostStatus.HIDDEN ORDER BY p.createdAt DESC")
    List<Post> findAllActivePosts();

    @Query("SELECT p FROM Post p JOIN FETCH p.subForum sf JOIN FETCH sf.category " +
           "WHERE sf.id = :subForumId AND p.deletedAt IS NULL AND p.status <> com.rikkei.forum.common.enums.PostStatus.HIDDEN ORDER BY p.createdAt DESC")
    List<Post> findActivePostsBySubForumId(@Param("subForumId") Long subForumId);

    @Query("SELECT p FROM Post p JOIN FETCH p.subForum sf JOIN FETCH sf.category " +
           "WHERE p.id = :id")
    Optional<Post> findByIdWithSubForum(@Param("id") Long id);
}
