package com.rikkei.forum.modules.auth.controller;

import com.rikkei.forum.modules.auth.dto.request.LoginRequest;
import com.rikkei.forum.modules.auth.dto.request.RegisterRequest;
import com.rikkei.forum.modules.auth.dto.response.LoginResponse;
import com.rikkei.forum.modules.auth.dto.response.RegisterResponse;
import com.rikkei.forum.modules.auth.dto.response.UserResponse;
import com.rikkei.forum.modules.auth.service.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<Void> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        String token = authService.login(request).accessToken();
        authService.createCookie(token, response);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(authService.getMe(userId));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@CookieValue(name = "accessToken", required = false) String token, HttpServletResponse response) {
        authService.deleteCookie(token, response);
        return ResponseEntity.ok().build();
    }
}
