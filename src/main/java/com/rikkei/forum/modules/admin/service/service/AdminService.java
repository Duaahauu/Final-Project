package com.rikkei.forum.modules.admin.service.service;

import com.rikkei.forum.modules.auth.dto.request.LoginRequest;
import com.rikkei.forum.modules.auth.dto.response.LoginResponse;
import com.rikkei.forum.modules.user.entity.User;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public interface AdminService {

    List<User> getAllUsers();

    User create(User user);

    LoginResponse login(LoginRequest loginRequest, String ipAddress, String deviceInfo );
    void logout(String accessToken, String refreshToken, HttpServletResponse response);
}
