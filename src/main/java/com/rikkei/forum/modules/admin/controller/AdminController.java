package com.rikkei.forum.modules.admin.controller;

import com.rikkei.forum.modules.admin.service.service.AdminService;
import com.rikkei.forum.modules.auth.dto.request.LoginRequest;
import com.rikkei.forum.modules.auth.dto.response.LoginResponse;
import com.rikkei.forum.modules.auth.dto.response.UserResponse;
import com.rikkei.forum.modules.auth.service.service.AuthService;
import com.rikkei.forum.modules.user.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/admin")

@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final AuthService authService;


    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = adminService.getAllUsers().stream()
                .map(UserResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@RequestBody User user) {
        User createdUser = adminService.create(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponse(createdUser));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse>  login (
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse response) {
        String ipAddress = servletRequest.getRemoteAddr();
        String deviceInfo = servletRequest.getHeader("User-Agent");

        LoginResponse tokens = adminService.login(request, ipAddress, deviceInfo);
        authService.createCookie(tokens.accessToken(), response, "/admin");
        authService.createRefreshCookie(tokens.refreshToken(), response, "/admin");
        return ResponseEntity.ok(tokens);

}
}
