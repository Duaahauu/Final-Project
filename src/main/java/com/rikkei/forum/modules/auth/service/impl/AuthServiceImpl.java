package com.rikkei.forum.modules.auth.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.modules.auth.dto.request.LoginRequest;
import com.rikkei.forum.modules.auth.dto.request.RegisterRequest;
import com.rikkei.forum.modules.auth.dto.response.LoginResponse;
import com.rikkei.forum.modules.auth.dto.response.UserResponse;
import com.rikkei.forum.modules.auth.entity.Role;
import com.rikkei.forum.modules.auth.entity.User;
import com.rikkei.forum.modules.auth.repository.UserRepository;
import com.rikkei.forum.modules.auth.service.service.AuthService;
import com.rikkei.forum.modules.auth.service.service.RoleService;
import com.rikkei.forum.modules.auth.util.PasswordStrength;
import com.rikkei.forum.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public User register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mật khẩu xác nhận không khớp");
        }
        if (PasswordStrength.evaluate(request.getPassword()) == PasswordStrength.WEAK) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Mật khẩu quá yếu. Cần có ít nhất 1 trong: chữ hoa, số, ký tự đặc biệt");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username đã tồn tại");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email đã tồn tại");
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());
        Role userRole = roleService.findOrCreate("ROLE_USER");

        String fullName = buildFullName(request.getLastName(), request.getFirstName());

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(hashedPassword)
                .fullName(fullName)
                .roles(new java.util.HashSet<>(Set.of(userRole)))
                .build();

        return userRepository.save(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sai email hoặc mật khẩu"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Sai email hoặc mật khẩu");
        }

        String token = jwtUtil.generateToken(user.getUsername());
        return new LoginResponse(token, new UserResponse(user));
    }

    @Override
    public UserResponse getMe(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User không tồn tại"));
        return new UserResponse(user);
    }

    @Override
    public void logout(String token) {
        if (token == null || token.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Token không hợp lệ");
        }
        if (!jwtUtil.isValid(token)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Token đã hết hạn hoặc không hợp lệ");
        }
        jwtUtil.blacklistToken(token);
    }

    private String buildFullName(String lastName, String firstName) {
        if (lastName == null && firstName == null) return null;
        if (lastName == null) return firstName.trim();
        if (firstName == null) return lastName.trim();
        return (lastName.trim() + " " + firstName.trim()).trim();
    }
}
