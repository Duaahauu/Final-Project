package com.rikkei.forum.modules.user.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.user.dto.response.UserProfileResponse;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.user.entity.Role;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.user.repository.UserRepository;
import com.rikkei.forum.modules.user.service.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public UserResponse getProfile(Long userId) {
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
        return new UserResponse(user);
    }
}
