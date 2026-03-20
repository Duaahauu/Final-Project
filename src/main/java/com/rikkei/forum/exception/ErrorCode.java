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
    FORUM_UPLOAD_FILE_REQUIRED(
            HttpStatus.BAD_REQUEST,
            "forum.upload.file_required"
    ),
    FORUM_UPLOAD_FILE_TOO_LARGE(
            HttpStatus.BAD_REQUEST,
            "forum.upload.file_too_large"
    ),
    FORUM_UPLOAD_FILE_TYPE_NOT_ALLOWED(
            HttpStatus.BAD_REQUEST,
            "forum.upload.file_type_not_allowed"
    ),
    FORUM_UPLOAD_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "forum.upload.not_found"
    ),
    FORUM_POST_ATTACHMENTS_EXCEEDED(
            HttpStatus.BAD_REQUEST,
            "forum.post.attachments_exceeded"
    ),
    FORUM_CLOUDINARY_NOT_CONFIGURED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "forum.cloudinary.not_configured"
    ),

    // ===================== USER =======================
    USER_GET_ADMIN_PROFILE(
            HttpStatus.FORBIDDEN,
            "user.get_admin_profile"
    ),
    USER_FRIEND_REQUEST_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "user.friend.request_not_found"
    ),
    USER_FRIEND_SELF_ADDED(
            HttpStatus.FORBIDDEN,
            "user.friend.self_added"
    ),
    USER_FRIEND_ALREADY_FRIEND(
            HttpStatus.FORBIDDEN,
            "user.friend.already_friend"
    ),
    USER_FRIEND_ALREADY_PENDING(
            HttpStatus.FORBIDDEN,
            "user.friend.already_pending"
    ),
    USER_FRIEND_NOT_OWNER_ACTION(
            HttpStatus.FORBIDDEN,
            "user.friend.not_owner_action"
    ),
    USER_FRIEND_ALREADY_PROCESSED(
            HttpStatus.FORBIDDEN,
            "user.friend.already_processed"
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
    USER_FRIEND_BLOCKED(
            HttpStatus.FORBIDDEN,
            "user.friend.block_request"
    ),

    // Placeholder Error Code nếu chưa xác định được lỗi.
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "message.invalid_request"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "message.unexpected_error");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
