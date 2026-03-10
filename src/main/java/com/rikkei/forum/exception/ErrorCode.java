package com.rikkei.forum.exception;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // ===================== AUTHENTICATION =======================

    PASSWORD_NOT_MATCH(
            HttpStatus.BAD_REQUEST,
            "auth.password.not_match"
    ),
    PASSWORD_TOO_WEAK(
            HttpStatus.BAD_REQUEST,
            "auth.password.too_weak"
    ),
    USERNAME_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "auth.username.existed"
    ),
    EMAIL_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "auth.email.existed"
    ),
    INVALID_CREDENTIALS(
            HttpStatus.UNAUTHORIZED,
            "auth.invalid_credentials"
    ),
    USER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "auth.user.user_not_found"
    ),

    // ===================== AUTHORIZATION =======================
    FORBIDDEN(
            HttpStatus.FORBIDDEN,
            "auth.forbidden"
    ),

    // ===================== ROLES =======================
    ROLE_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "role.not_found"
    ),
    ROLE_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "role.already_exists"
    ),
    ROLE_ALREADY_ASSIGNED(
            HttpStatus.CONFLICT,
            "role.already_assigned"
    ),
    ROLE_NOT_ASSIGNED(
            HttpStatus.BAD_REQUEST,
            "role.not_assigned"
    ),

    // ===================== TOKEN =======================
    ACCESS_TOKEN_NOT_EXSITED(
            HttpStatus.UNAUTHORIZED,
            "auth.token.invalid_refresh"
    ),

    INVALID_ACCESS_TOKEN(
            HttpStatus.UNAUTHORIZED,
            "auth.token.invalid_access"
    ),

    EXPIRED_REFRESH_TOKEN(
            HttpStatus.UNAUTHORIZED,
            "auth.token.expired"
    ),

    TOKEN_REVOKED(
            HttpStatus.UNAUTHORIZED,
            "auth.token.revoked"
    ),



    // TODO: Placeholder code nếu chưa biết xử lí exception
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "Invalid request data"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");

    private final HttpStatus status;
    @Setter
    private String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
