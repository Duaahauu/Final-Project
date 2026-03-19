package com.rikkei.forum.modules.user.service.service;

import com.rikkei.forum.modules.user.dto.request.SendFriendRequestDto;
import com.rikkei.forum.modules.user.dto.response.FriendRequestResponse;
import com.rikkei.forum.modules.user.dto.response.FriendResponse;
import com.rikkei.forum.modules.user.dto.response.UserResponse;

import java.util.List;

public interface FriendService {
    FriendRequestResponse sendRequest(Long senderId, SendFriendRequestDto request);
    FriendRequestResponse acceptRequest(Long senderId, Long requestId);
    FriendRequestResponse rejectRequest(Long senderId, Long requestId);
    List<FriendRequestResponse> getPendingRequests(Long userId);
    List<FriendResponse> getListOfFriends(Long userId);
}
