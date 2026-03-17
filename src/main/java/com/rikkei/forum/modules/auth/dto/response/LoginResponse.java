package com.rikkei.forum.modules.auth.dto.response;

public record LoginResponse(
        String accessToken,
        String refreshToken
) {
}
