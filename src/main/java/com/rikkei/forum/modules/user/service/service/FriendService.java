package com.rikkei.forum.modules.user.service.service;

import com.rikkei.forum.modules.user.dto.request.AcceptRejectFriendDto;
import com.rikkei.forum.modules.user.dto.request.SendFriendRequestDto;
import com.rikkei.forum.modules.user.dto.response.FriendRequestResponse;

public interface FriendService {
    FriendRequestResponse sendRequest(SendFriendRequestDto request);
    FriendRequestResponse acceptRequest(AcceptRejectFriendDto acceptRequest);
    FriendRequestResponse rejectRequest(AcceptRejectFriendDto rejectRequest);
}
