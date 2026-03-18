package com.rikkei.forum.modules.user.repository;

import com.rikkei.forum.modules.user.entity.Friend;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FriendRepository extends JpaRepository<Friend, Long> {
    boolean existsByUser1IdAndUser2Id(Long user1Id, Long user2Id);
}
