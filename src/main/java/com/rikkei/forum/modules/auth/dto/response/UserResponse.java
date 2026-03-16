package com.rikkei.forum.modules.auth.dto.response;

import com.rikkei.forum.modules.user.entity.Role;
import com.rikkei.forum.modules.user.entity.User;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class UserResponse {

    private final Long id;
    private final String username;
    private final String email;
    private final String fullName;
    private final String status;
    private final Boolean isVerified;
    private final LocalDateTime createdAt;
    private final List<String> roles;

    public UserResponse(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.fullName = user.getFullName();
        this.status = user.getStatus();
        this.isVerified = user.getIsVerified();
        this.createdAt = user.getCreatedAt();
        this.roles = user
                .getRoles()
                .stream()
                .map(Role::getName)
                .toList();
    }
}
