package com.rikkei.forum.modules.auth.dto.response;

public record RegisterResponse(
        String message,
        boolean requiresSurvey
) {
}