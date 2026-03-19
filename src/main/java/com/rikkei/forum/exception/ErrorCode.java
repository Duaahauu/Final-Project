package com.rikkei.forum.exception;

import lombok.Getter;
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
    ADMIN_LOGGING_IN_USER_PAGE(
            HttpStatus.FORBIDDEN,
            "auth.admin_logging_in_user_page"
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
    ROLE_REVOKED_NOT_ALLOWED(
            HttpStatus.FORBIDDEN,
            "role.revoked_not_allowed"
    ),
    ROLE_DELETED_NOT_ALLOWED(
            HttpStatus.FORBIDDEN,
            "role.deleted_not_allowed"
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

    // ===================== FORUM =======================
    FORUM_CATEGORY_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "forum.category.not_found"
    ),
    FORUM_CATEGORY_DELETED(
            HttpStatus.NOT_FOUND,
            "forum.category.not_found"
    ),
    FORUM_CATEGORY_SLUG_EXISTS(
            HttpStatus.CONFLICT,
            "forum.category.slug_exists"
    ),
    FORUM_SUBFORUM_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "forum.subforum.not_found"
    ),
    FORUM_SUBFORUM_SLUG_EXISTS(
            HttpStatus.CONFLICT,
            "forum.subforum.slug_exists"
    ),
    FORUM_POST_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "forum.post.not_found"
    ),
    FORUM_POST_INVALID_STATUS(
            HttpStatus.BAD_REQUEST,
            "forum.post.invalid_status"
    ),
    FORUM_POST_DELETED(
            HttpStatus.NOT_FOUND,
            "forum.post_deleted"
    ),
    FORUM_POST_ATTACHMENT_EMPTY(
            HttpStatus.BAD_REQUEST,
            "forum.post.attachment.empty"
    ),
    FORUM_POST_ATTACHMENT_TOO_MANY(
            HttpStatus.BAD_REQUEST,
            "forum.post.attachment.too_many"
    ),
    FORUM_POST_ATTACHMENT_TOO_LARGE(
            HttpStatus.BAD_REQUEST,
            "forum.post.attachment.too_large"
    ),
    FORUM_POST_ATTACHMENT_INVALID_TYPE(
            HttpStatus.BAD_REQUEST,
            "forum.post.attachment.invalid_type"
    ),
    FORUM_POST_ATTACHMENT_INVALID_PATH(
            HttpStatus.BAD_REQUEST,
            "forum.post.attachment.invalid_path"
    ),
    FORUM_POST_ATTACHMENT_NOT_FOUND(
            HttpStatus.BAD_REQUEST,
            "forum.post.attachment.not_found"
    ),
    FORUM_POST_ATTACHMENT_STORE_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "forum.post.attachment.store_failed"
    ),

    // ===================== USER =======================
    USER_GET_ADMIN_PROFILE(
        HttpStatus.FORBIDDEN,
        "user.get_admin_profile"),

    // ===================== SURVEY =======================
    SURVEY_ALREADY_SUBMITTED(
            HttpStatus.CONFLICT,
            "survey.already_submitted"

    ),
    SURVEY_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "survey.not_found"
    ),

    // Placeholder Error Code nếu chưa xác định được lỗi.
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "Invalid request data"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
