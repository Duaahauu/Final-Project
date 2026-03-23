package com.rikkei.forum.modules.user.repository;

import com.rikkei.forum.modules.user.entity.Follow;
import com.rikkei.forum.modules.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FollowRepository extends JpaRepository<Follow, Long> {
    boolean existsByFollowerIdAndFollowingId(Long followerId, Long followingId);
    void deleteByFollowerIdAndFollowingId(Long followerId, Long followingId);
    @Query("""
        SELECT u
        FROM Follow f
        JOIN User u ON u.id = f.followingId
        WHERE f.followerId = :userId
    """)
    Page<User> findFollowing(@Param("userId") Long userId, Pageable pageable);
    @Query("""
    SELECT u
    FROM Follow f
    JOIN User u ON u.id = f.followerId
    WHERE f.followingId = :userId
""")
    Page<User> findFollowers(@Param("userId") Long userId, Pageable pageable);
}
