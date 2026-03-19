package com.rikkei.forum.modules.user.repository;

import com.rikkei.forum.modules.user.entity.Friend;
import com.rikkei.forum.modules.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface FriendRepository extends JpaRepository<Friend, Long> {
    boolean existsByUser1IdAndUser2Id(Long user1Id, Long user2Id);
    @Query("""
        SELECT\s
            CASE\s
                WHEN f.user1.id = :userId THEN f.user2
                ELSE f.user1
            END
        FROM Friend f
        WHERE f.user1.id = :userId OR f.user2.id = :userId
   \s""")
    List<User> findFriendsOfUser(Long userId);
}
