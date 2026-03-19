package com.rikkei.forum.modules.admin.controller;

import com.rikkei.forum.modules.admin.service.service.AdminService;
import com.rikkei.forum.modules.auth.dto.request.LoginRequest;
import com.rikkei.forum.modules.auth.dto.response.LoginResponse;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.auth.service.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@Slf4j
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final AuthService authService;
    private final MessageSource messageSource;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        log.info("Đang lấy thông tin của tất cả Người dùng...");
        List<UserResponse> users = adminService.getAllUsers().stream()
                .map(UserResponse::new)
                .collect(Collectors.toList());
        log.info("Đã truy xuất thông tin của tất cả Người dùng.");
        return ResponseEntity.ok(users);
    }

    @PreAuthorize("permitAll()")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse>  login (
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse response) {
        String ipAddress = servletRequest.getRemoteAddr();
        String deviceInfo = servletRequest.getHeader("User-Agent");

        LoginResponse tokens = adminService.login(request, ipAddress, deviceInfo);
        authService.createCookie(tokens.accessToken(), response);
        authService.createRefreshCookie(tokens.refreshToken(), response);
        return ResponseEntity.ok(tokens);

    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @CookieValue(name = "accessToken", required = false) String accessToken,
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response) {
        adminService.logout(accessToken, refreshToken, response);
        String message = messageSource.getMessage("auth.logout.success", null, null);
        return ResponseEntity.ok(message);
    }
}
