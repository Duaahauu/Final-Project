package com.rikkei.forum.modules.user.service.service;

import com.rikkei.forum.modules.user.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FollowService {
    void followUser(Long followerId, Long targetId);
    void unfollowUser(Long followerId, Long targetId);
    Page<UserResponse> getFollowings(Long userId, Pageable pageable);
    Page<UserResponse> getFollowers(Long userId, Pageable pageable);
}
