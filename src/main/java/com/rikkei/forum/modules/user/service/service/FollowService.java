package com.rikkei.forum.modules.user.service.service;

public interface FollowService {
    void followUser(Long followerId, Long targetId);
    void unfollowUser(Long followerId, Long targetId);
}
