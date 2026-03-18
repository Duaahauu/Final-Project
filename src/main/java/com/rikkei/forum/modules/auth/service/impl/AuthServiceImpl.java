package com.rikkei.forum.modules.auth.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.auth.dto.request.LoginRequest;
import com.rikkei.forum.modules.auth.dto.request.RegisterRequest;
import com.rikkei.forum.modules.auth.dto.response.LoginResponse;
import com.rikkei.forum.modules.auth.dto.response.RegisterResponse;
import com.rikkei.forum.modules.user.dto.response.UserProfileResponse;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.user.entity.Role;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.auth.service.service.AuthService;
import com.rikkei.forum.modules.auth.service.service.RefreshTokenService;
import com.rikkei.forum.modules.user.service.service.RoleService;

import com.rikkei.forum.modules.auth.util.PasswordStrength;
import com.rikkei.forum.modules.user.repository.UserRepository;
import com.rikkei.forum.security.service.InvalidTokenService;
import com.rikkei.forum.security.service.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final InvalidTokenService invalidTokenService;
    private final RefreshTokenService refreshTokenService;

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        log.info("Người dùng đang đăng kí: {}", request.getEmail());
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            log.warn("Người dùng: {} nhập mật khẩu không khớp với xác nhận mật khẩu", request.getEmail());
            throw new ApiException(ErrorCode.PASSWORD_NOT_MATCH);
        }
        if (PasswordStrength.evaluate(request.getPassword()) == PasswordStrength.WEAK) {
            log.warn("Người dùng: {} nhập mật khẩu rất yếu", request.getEmail());
            throw new ApiException(ErrorCode.PASSWORD_TOO_WEAK);
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("Người dùng: {} nhập username đã tồn tại", request.getEmail());
            throw new ApiException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Người dùng: {} nhập email đã tồn tại", request.getEmail());
            throw new ApiException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());
        String fullName = buildFullName(request.getLastName(), request.getFirstName());

        log.info("Đăng ký người dùng với Vai trò: ROLE_USER");
        Role role = roleService.findRole("ROLE_USER");
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(hashedPassword)
                .fullName(fullName)
                .roles(Set.of(role))
                .build();

        userRepository.save(user);
        log.info("Người dùng: {} đã đăng ký thành công. Đang yêu cầu xác thực email.", request.getEmail());

        return new RegisterResponse(
                "Đăng ký thành công. Hãy xác thực email của bạn.",
                true
        );
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request, String ipAddress, String deviceInfo) {
        log.info("Người dùng đang đăng nhập: {}", request.getEmail());
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Người dùng: {} đăng nhập sai email", request.getEmail());
                    return new ApiException(ErrorCode.INVALID_CREDENTIALS);
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Người dùng: {} đăng nhập sai mật khẩu", request.getEmail());
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
        }

        // Không cho phép admin login vào trang user

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .toList();

        if (roles.contains("ROLE_ADMIN")) {
            log.warn("Từ chối đăng nhập với Người dùng: {} vì họ là ADMIN", request.getEmail());
            throw new ApiException(ErrorCode.ADMIN_LOGGING_IN_USER_PAGE);
        }

        log.info("Đang khởi tạo access token và refresh token cho người dùng: {}", request.getEmail());
        String accessToken = jwtService.generateAccessToken(user.getId(), roles);
        String refreshToken = UUID.randomUUID().toString();

        refreshTokenService.save(user, refreshToken, ipAddress, deviceInfo);
        log.info("Người dùng: {} đã đăng nhập thành công.", request.getEmail());

        return new LoginResponse(accessToken, refreshToken);
    }

    @Override
    public UserProfileResponse getMe(Long userId) {
        log.info("Đang lấy thông tin người dùng theo ID: {}", userId);
        if (userId == null) {
            throw new ApiException(ErrorCode.USER_NOT_FOUND);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("Không tìm thấy người dùng theo ID: {}", userId);
                    return new ApiException(ErrorCode.USER_NOT_FOUND);
                });
        log.info("Đã lấy thông tin người dùng theo ID: {}", userId);
        return new UserProfileResponse(user);
    }


    private String buildFullName(String lastName, String firstName) {
        if (lastName == null && firstName == null) return null;
        if (lastName == null) return firstName.trim();
        if (firstName == null) return lastName.trim();
        return (lastName.trim() + " " + firstName.trim()).trim();
    }
    // Tạo refreshToken cookie
    @Override
    public void createCookie(String token, HttpServletResponse response) {
        Cookie cookie = new Cookie("accessToken", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(cookie);
    }

    @Override
    public void createRefreshCookie(String token, HttpServletResponse response) {
        Cookie cookie = new Cookie("refreshToken", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(30 * 24 * 60 * 60);
        response.addCookie(cookie);
    }

    // Xóa refreshToken cookie
    @Override
    public void deleteRefreshCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("refreshToken", "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
    // Validate refresh token -> trả về access token mới
    @Override
    @Transactional(readOnly = true)
    public String refreshAccessToken(String refreshToken) {
        User user = refreshTokenService.validateAndGetUser(refreshToken);
        List<String> roles = user
                .getRoles()
                .stream()
                .map(Role::getName)
                .toList();
        return jwtService.generateAccessToken(user.getId(), roles);
    }

    @Override
    public void deleteCookie(String token, HttpServletResponse response) {
        Cookie cookie = new Cookie("accessToken", "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    @Override
    @Transactional(readOnly = true)
    public void checkRefreshToken(String refreshToken) {
        refreshTokenService.validateAndGetUser(refreshToken);
    }

    @Override
    @Transactional
    public void logout(String accessToken, String refreshToken, HttpServletResponse response) {
        if (accessToken != null) {
            invalidTokenService.invalidate(accessToken);
            deleteCookie(accessToken, response);
        }
        if (refreshToken != null) {
            refreshTokenService.revoke(refreshToken);
            deleteRefreshCookie(response);
        }
    }
}
