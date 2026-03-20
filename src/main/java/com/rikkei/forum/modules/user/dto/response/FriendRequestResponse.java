package com.rikkei.forum.modules.user.dto.response;

import java.time.LocalDateTime;

public record FriendRequestResponse(
        Long id,
        Long senderId,
        Long receiverId,
        String status,
        LocalDateTime createdAt
) {
}
