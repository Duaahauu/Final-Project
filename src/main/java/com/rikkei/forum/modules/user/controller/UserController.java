package com.rikkei.forum.modules.user.controller;

import com.rikkei.forum.modules.auth.service.service.AuthService;
import com.rikkei.forum.modules.user.dto.request.UserProfileUpdateRequest;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.user.service.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/users")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER')")
public class UserController {

    private final UserService userService;

    // Xem Hồ sơ của người khác
    // throw error nếu:
    // + xem Hồ sơ admin
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getProfile(userId));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> update(@PathVariable Long userId, UserProfileUpdateRequest request) {
        return ResponseEntity.ok(userService.update(userId, request));
    }
}
