package com.rikkei.forum.modules.user.dto.request;

public record SendFriendRequestDto(
        Long senderId,
        Long receiverId
) {
}
