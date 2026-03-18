package com.rikkei.forum.modules.user.service.service;

import com.rikkei.forum.modules.user.dto.response.UserResponse;

public interface UserService {
    UserResponse getProfile(Long userId);
}
