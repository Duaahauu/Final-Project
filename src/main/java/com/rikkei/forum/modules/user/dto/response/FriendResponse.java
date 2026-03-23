package com.rikkei.forum.modules.user.dto.response;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class FriendResponse {
    private Long id;
    private String username;
    private String avatar;
}
