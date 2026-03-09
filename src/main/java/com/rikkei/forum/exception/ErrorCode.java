package com.rikkei.forum.exception;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // ===================== AUTHENTICATION =======================

    PASSWORD_NOT_MATCH(
            HttpStatus.BAD_REQUEST,
            "Mật khẩu xác nhận không khớp"
    ),
    PASSWORD_TOO_WEAK(
            HttpStatus.BAD_REQUEST,
            "Mật khẩu quá yếu. Cần có ít nhất 1 trong: chữ hoa, số, ký tự đặc biệt"
    ),
    USERNAME_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "Username đã tồn tại"
    ),
    EMAIL_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "Email đã tồn tại"
    ),
    INVALID_EMAIL_OR_PASSWORD(
            HttpStatus.UNAUTHORIZED,
            "Sai email hoặc mật khẩu"
    ),
    USER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "User không tồn tại"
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
