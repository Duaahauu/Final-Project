package com.rikkei.forum.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorResponse> handleGeneralException(ApiException ex, HttpServletRequest request) {
        ErrorCode code = ex.getErrorCode();

        String message = messageSource.getMessage(
                code.getMessage(),
                null,
                null
        );

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now().toString(),
                code.getStatus().value(),
                message,
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(code.getStatus()).body(error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        String message = messageSource.getMessage(
                ErrorCode.FORBIDDEN.getMessage(), null, null);

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now().toString(),
                HttpStatus.FORBIDDEN.value(),
                message,
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(err ->
                        fieldErrors.put(err.getField(), err.getDefaultMessage())
                );

        String validation_title = messageSource.getMessage("message.validation_failed", null, null);

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now().toString(),
                HttpStatus.BAD_REQUEST.value(),
                validation_title,
                request.getRequestURI(),
                fieldErrors
        );

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSize(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        String message = messageSource.getMessage(
                ErrorCode.FORUM_UPLOAD_FILE_TOO_LARGE.getMessage(),
                null,
                null
        );

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now().toString(),
                ErrorCode.FORUM_UPLOAD_FILE_TOO_LARGE.getStatus().value(),
                message,
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(ErrorCode.FORUM_UPLOAD_FILE_TOO_LARGE.getStatus()).body(error);
    }
}
