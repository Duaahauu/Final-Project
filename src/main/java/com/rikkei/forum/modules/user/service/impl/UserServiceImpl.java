package com.rikkei.forum.modules.user.service.impl;

import com.rikkei.forum.common.mapper.UserMapper;
import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.user.dto.request.UserProfileUpdateRequest;
import com.rikkei.forum.modules.user.dto.response.UserProfileResponse;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.user.entity.Role;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.user.repository.UserRepository;
import com.rikkei.forum.modules.user.service.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    private final UserMapper userMapper;

    @Override
    public UserResponse getProfile(Long userId) {
        log.info("Đang lấy thông tin người dùng theo ID: {}", userId);
        if (userId == null) {
            throw new ApiException(ErrorCode.USER_NOT_FOUND);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy người dùng theo ID: {}", userId);
                    return new ApiException(ErrorCode.USER_NOT_FOUND);
                });

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .toList();

        if (roles.contains("ROLE_ADMIN")) {
            log.warn("[Cảnh báo] Chặn Người dùng xem hồ sơ của Quản trị viên: {}", userId);
            throw new ApiException(ErrorCode.USER_GET_ADMIN_PROFILE);
        }

        log.info("Đã lấy thông tin người dùng theo ID: {}", userId);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse update(Long userId, UserProfileUpdateRequest request) {
        log.info("Đang lấy thông tin người dùng theo ID: {}", userId);
        if (userId == null) {
            throw new ApiException(ErrorCode.USER_NOT_FOUND);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy người dùng theo ID: {}", userId);
                    return new ApiException(ErrorCode.USER_NOT_FOUND);
                });

        log.info("Đang cập nhật thông tin của người dùng theo ID: {}", userId);
        User updated = userMapper.updateUser(user, request);

        UserResponse response = new UserResponse(userRepository.save(updated));
        log.info("Cập nhật thành công người dùng theo ID: {}", userId);
        return response;
    }
}
