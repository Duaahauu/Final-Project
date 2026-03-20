package com.rikkei.forum.common.mapper;

import com.rikkei.forum.modules.user.dto.request.UserProfileUpdateRequest;
import com.rikkei.forum.modules.user.dto.response.UserProfileResponse;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(user);
    }
      
    public User updateUser(User existing, UserProfileUpdateRequest request) {
        existing.setEmail(request.email());
        existing.setUsername(request.username());
        existing.setFullName(request.fullName());
        existing.setAvatarUrl(request.avatarUrl());
        existing.setBio(request.bio());

        return existing;
    }
}
