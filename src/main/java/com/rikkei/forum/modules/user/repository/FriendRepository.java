package com.rikkei.forum.modules.user.repository;

import com.rikkei.forum.modules.user.entity.Friend;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FriendRepository extends JpaRepository<Friend, Long> {
    boolean existsByUser1IdAndUser2Id(Long user1Id, Long user2Id);

    @Query("SELECT f FROM Friend f WHERE f.user1.id = :userId OR f.user2.id = :userId")
    Page<Friend> findFriendsByUserId(@Param("userId") Long userId, Pageable pageable);

    void deleteByUser1IdAndUser2Id(Long user1Id, Long user2Id);
}
