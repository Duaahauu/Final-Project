package com.rikkei.forum.modules.admin.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.admin.repository.AdminRepository;
import com.rikkei.forum.modules.admin.service.service.AdminService;
import com.rikkei.forum.modules.auth.dto.request.LoginRequest;
import com.rikkei.forum.modules.auth.dto.response.LoginResponse;
import com.rikkei.forum.modules.auth.service.service.AuthService;
import com.rikkei.forum.modules.auth.service.service.RefreshTokenService;
import com.rikkei.forum.modules.user.entity.Role;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.user.repository.UserRepository;
import com.rikkei.forum.security.service.InvalidTokenService;
import com.rikkei.forum.security.service.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final InvalidTokenService invalidTokenService;
    private final AuthService authService;

    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public LoginResponse login(LoginRequest request, String ipAddress, String deviceInfo) {
        log.info("Quản trị viên đang đăng nhập: {}", request.getEmail());
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Quản trị viên: {} đăng nhập sai email", request.getEmail());
                    return new ApiException(ErrorCode.INVALID_CREDENTIALS);
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Quản trị viên: {} đăng nhập sai mật khẩu", request.getEmail());
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
        }

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .toList();

        if (!roles.contains("ROLE_ADMIN")) {
            log.warn("Người dùng {} không có quyền ADMIN", request.getEmail());
            throw new ApiException(ErrorCode.FORBIDDEN);
        }

        log.info("Đang khởi tạo access token và refresh token cho Quản trị viên: {}", request.getEmail());
        String accessToken = jwtService.generateAccessToken(user.getId(), roles);
        String refreshToken = UUID.randomUUID().toString();

        refreshTokenService.save(user, refreshToken, ipAddress, deviceInfo);
        log.info("Quản trị viên: {} đã đăng nhập thành công.", request.getEmail());

        return new LoginResponse(accessToken, refreshToken);

    }

    @Override
    @Transactional
    public void logout(String accessToken, String refreshToken, HttpServletResponse response) {
        if (accessToken != null) {
            invalidTokenService.invalidate(accessToken);
            authService.deleteCookie(accessToken, response, "/admin");
        }
        if (refreshToken != null) {
            refreshTokenService.revoke(refreshToken);
            authService.deleteRefreshCookie(response);
        }
    }
}
