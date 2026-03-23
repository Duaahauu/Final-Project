package com.rikkei.forum.modules.user.repository;

import com.rikkei.forum.common.enums.FriendRequestStatus;
import com.rikkei.forum.modules.user.dto.response.FriendRequestResponse;
import com.rikkei.forum.modules.user.entity.FriendRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {
    boolean existsBySenderIdAndReceiverIdAndStatus(
            Long senderId, Long receiverId, FriendRequestStatus status
    );
    void deleteBySenderIdAndReceiverIdAndStatus(
            Long senderId, Long receiverId, FriendRequestStatus status
    );
    List<FriendRequest> findByReceiverIdAndStatus(Long userId, FriendRequestStatus status);
}
