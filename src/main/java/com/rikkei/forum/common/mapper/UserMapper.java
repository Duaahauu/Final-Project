package com.rikkei.forum.common.mapper;

import com.rikkei.forum.modules.user.dto.response.FriendResponse;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(user);
    }

    public FriendResponse toFriendResponse(User user) {
        return FriendResponse
                .builder()
                .id(user.getId())
                .username(user.getUsername())
                .avatar(user.getAvatarUrl())
                .build();
    }
}
