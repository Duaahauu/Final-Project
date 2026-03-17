package com.rikkei.forum.modules.auth.controller;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.auth.dto.request.LoginRequest;
import com.rikkei.forum.modules.auth.dto.request.RegisterRequest;
import com.rikkei.forum.modules.auth.dto.response.LoginResponse;
import com.rikkei.forum.modules.auth.dto.response.RefreshTokenResponse;
import com.rikkei.forum.modules.auth.dto.response.RegisterResponse;
import com.rikkei.forum.modules.auth.dto.response.UserResponse;
import com.rikkei.forum.modules.auth.service.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final MessageSource messageSource;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse response) {
        // Lấy IP, thông tin thiết bị của client gửi request
        String ipAddress = servletRequest.getRemoteAddr();
        String deviceInfo = servletRequest.getHeader("User-Agent");

        LoginResponse tokens = authService.login(request, ipAddress, deviceInfo);
        authService.createCookie(tokens.accessToken(), response);
        authService.createRefreshCookie(tokens.refreshToken(), response);
        return ResponseEntity.ok(tokens);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(authService.getMe(userId));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @CookieValue(name = "accessToken", required = false) String accessToken,
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response) {
        authService.logout(accessToken, refreshToken, response);
        String message = messageSource.getMessage("auth.logout.success", null, null);
        return ResponseEntity.ok(message);
    }

    @PostMapping("/check-refresh")
    public ResponseEntity<String> checkRefresh(
            @CookieValue(name = "refreshToken", required = false) String refreshToken) {
        if (refreshToken == null) {
            throw new ApiException(ErrorCode.ACCESS_TOKEN_NOT_EXSITED);
        }
        authService.checkRefreshToken(refreshToken);
        return ResponseEntity.ok("Refresh Token hợp lệ");
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponse> refresh(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response) {
        if (refreshToken == null) {
            log.warn("Refresh token không tồn tại");
            throw new ApiException(ErrorCode.ACCESS_TOKEN_NOT_EXSITED);
        }
        log.info("Đang tạo access token mới dựa trên refresh token đang có: [{}]", refreshToken);
        String newAccessToken = authService.refreshAccessToken(refreshToken);
        authService.createCookie(newAccessToken, response);
        log.info("Đã tạo 1 access token!");
        return ResponseEntity.ok(new RefreshTokenResponse(newAccessToken));
    }






}
