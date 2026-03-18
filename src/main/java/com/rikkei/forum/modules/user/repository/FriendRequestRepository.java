package com.rikkei.forum.modules.user.repository;

import com.rikkei.forum.common.enums.FriendRequestStatus;
import com.rikkei.forum.modules.user.entity.FriendRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {
    boolean existsBySenderIdAndReceiverIdAndStatus(
            Long senderId, Long receiverId, FriendRequestStatus status
    );
    boolean existsByReceiverIdAndSenderIdAndStatus(
            Long receiverId, Long senderId, FriendRequestStatus status
    );
}
