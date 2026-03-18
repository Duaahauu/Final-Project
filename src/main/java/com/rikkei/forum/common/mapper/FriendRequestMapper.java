package com.rikkei.forum.common.mapper;

import com.rikkei.forum.modules.user.dto.response.FriendRequestResponse;
import com.rikkei.forum.modules.user.entity.FriendRequest;
import org.springframework.stereotype.Component;

@Component
public class FriendRequestMapper {
    public FriendRequestResponse toResponse(FriendRequest request) {
        return new FriendRequestResponse(
                request.getId(),
                request.getSender().getId(),
                request.getReceiver().getId(),
                request.getStatus().name(),
                request.getCreatedAt()
        );
    }
}
