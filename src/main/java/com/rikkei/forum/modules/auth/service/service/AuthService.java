package com.rikkei.forum.modules.auth.service.service;

import com.rikkei.forum.modules.auth.dto.request.LoginRequest;
import com.rikkei.forum.modules.auth.dto.request.RegisterRequest;
import com.rikkei.forum.modules.auth.dto.response.LoginResponse;
import com.rikkei.forum.modules.auth.dto.response.RegisterResponse;
import com.rikkei.forum.modules.auth.dto.response.UserResponse;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request, String ipAddress, String deviceInfo);

    UserResponse getMe(Long userId);

    void createCookie(String token, HttpServletResponse response, String path);

    void deleteCookie(String token, HttpServletResponse response, String path);

    void createRefreshCookie(String token, HttpServletResponse response, String path);

    void deleteRefreshCookie(HttpServletResponse response);

    String refreshAccessToken(String refreshToken);

    void checkRefreshToken(String refreshToken);

    void logout(String accessToken, String refreshToken, HttpServletResponse response);
}
