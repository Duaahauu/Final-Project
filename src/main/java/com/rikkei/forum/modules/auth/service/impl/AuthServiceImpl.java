package com.rikkei.forum.modules.auth.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.auth.dto.request.LoginRequest;
import com.rikkei.forum.modules.auth.dto.request.RegisterRequest;
import com.rikkei.forum.modules.auth.dto.response.LoginResponse;
import com.rikkei.forum.modules.auth.dto.response.RegisterResponse;
import com.rikkei.forum.modules.auth.dto.response.UserResponse;
import com.rikkei.forum.modules.user.entity.Role;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.auth.service.service.AuthService;
import com.rikkei.forum.modules.auth.service.service.RoleService;
import com.rikkei.forum.modules.auth.util.PasswordStrength;
import com.rikkei.forum.modules.user.repository.UserRepository;
import com.rikkei.forum.security.service.InvalidTokenService;
import com.rikkei.forum.security.service.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final InvalidTokenService invalidTokenService;

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ApiException(ErrorCode.PASSWORD_NOT_MATCH);
        }
        if (PasswordStrength.evaluate(request.getPassword()) == PasswordStrength.WEAK) {
            throw new ApiException(ErrorCode.PASSWORD_TOO_WEAK);
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ApiException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());
        Role userRole = roleService.findOrCreate("ROLE_USER");

        String fullName = buildFullName(request.getLastName(), request.getFirstName());

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(hashedPassword)
                .fullName(fullName)
                .roles(Set.of(userRole))
                .build();

        userRepository.save(user);

        return new RegisterResponse(
                "Đăng ký thành công. Hãy xác thực email của bạn."
        );
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
        }

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .toList();

        String accessToken = jwtService.generateAccessToken(user.getId(), roles);
        String refreshToken = jwtService.generateRefreshToken(user.getId());
        return new LoginResponse(accessToken, refreshToken);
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

    @Override
    public UserResponse getMe(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));
        return new UserResponse(user);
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
        if (!jwtService.verifySignature(refreshToken)) {
            throw new ApiException(ErrorCode.ACCESS_TOKEN_NOT_EXSITED);
        }
        if (!jwtService.isRefreshToken(refreshToken)) {
            throw new ApiException(ErrorCode.INVALID_ACCESS_TOKEN);
        }
        if (invalidTokenService.isInvalid(refreshToken)) {
            throw new ApiException(ErrorCode.TOKEN_REVOKED);
        }
        Long userId = jwtService.extractUserId(refreshToken);
        if (!jwtService.verifyToken(refreshToken, userId)) {
            throw new ApiException(ErrorCode.EXPIRED_REFRESH_TOKEN);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND));
        List<String> roles = user.getRoles().stream().map(Role::getName).toList();
        return jwtService.generateAccessToken(userId, roles);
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
    public void logout(String accessToken, String refreshToken, HttpServletResponse response) {
        invalidTokenService.invalidate(accessToken);
        invalidTokenService.invalidate(refreshToken);
        deleteCookie(accessToken, response);
        deleteRefreshCookie(response);
    }
}
