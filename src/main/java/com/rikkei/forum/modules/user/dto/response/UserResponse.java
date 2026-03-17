package com.rikkei.forum.modules.user.dto.response;

public record UserResponse(
        String username,
        String fullName,
        String email,
        String avatarUrl,
        String bio
) {
}
