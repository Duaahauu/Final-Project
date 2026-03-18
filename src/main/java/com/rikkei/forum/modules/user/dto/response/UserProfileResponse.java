package com.rikkei.forum.modules.user.dto.response;

import com.rikkei.forum.modules.user.entity.User;
import lombok.Getter;

@Getter
public class UserProfileResponse extends UserResponse {

    private final String bio;
    private final Integer pointBalance;

    public UserProfileResponse(User user) {
        super(user);
        this.bio = user.getBio();
        this.pointBalance = user.getPointBalance();
    }
}
