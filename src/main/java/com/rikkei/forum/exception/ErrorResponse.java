package com.rikkei.forum.exception;

public record ErrorResponse(
        String timestamp,
        Integer status,
        String message,
        String path,
        Object details
) {
}
