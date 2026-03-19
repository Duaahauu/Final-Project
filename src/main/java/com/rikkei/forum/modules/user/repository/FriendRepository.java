package com.rikkei.forum.modules.user.repository;

import com.rikkei.forum.modules.user.entity.Friend;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FriendRepository extends JpaRepository<Friend, Long> {
    boolean existsByUser1IdAndUser2Id(Long user1Id, Long user2Id);

    List<Friend> findByUser1IdOrUser2Id(Long user1Id, Long user2Id);
}
