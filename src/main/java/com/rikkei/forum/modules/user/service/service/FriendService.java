package com.rikkei.forum.modules.user.service.service;

import com.rikkei.forum.modules.user.dto.response.FriendRequestResponse;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FriendService {
    FriendRequestResponse sendRequest(Long senderId, Long receiverId);
    FriendRequestResponse acceptRequest(Long receiverId, Long requestId);
    FriendRequestResponse rejectRequest(Long receiverId, Long requestId);
    List<FriendRequestResponse> getPendingRequests(Long userId);
    Page<UserResponse> getListOfFriends(Long userId, Pageable pageable);
    void cancelFriend(Long user1Id, Long user2Id);
}
