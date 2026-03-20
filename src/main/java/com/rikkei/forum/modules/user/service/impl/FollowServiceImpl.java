package com.rikkei.forum.modules.user.service.impl;

import com.rikkei.forum.common.mapper.UserMapper;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.user.entity.Follow;
import com.rikkei.forum.modules.user.repository.FollowRepository;
import com.rikkei.forum.modules.user.service.service.FollowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FollowServiceImpl implements FollowService {
    private final FollowRepository followRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public void followUser(Long followerId, Long targetId) {
        if (followerId.equals(targetId)) {
            throw new RuntimeException("Cannot follow yourself");
        }

        // check already follow
        if (followRepository.existsByFollowerIdAndFollowingId(followerId, targetId)) {
            throw new RuntimeException("Already following");
        }

        Follow follow = Follow.builder()
                .followerId(followerId)
                .followingId(targetId)
                .build();

        followRepository.save(follow);
    }

    @Override
    @Transactional
    public void unfollowUser(Long followerId, Long targetId) {
        followRepository.deleteByFollowerIdAndFollowingId(followerId, targetId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getFollowings(Long userId, Pageable pageable) {
        return followRepository
                .findFollowing(userId, pageable)
                .map(userMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getFollowers(Long userId, Pageable pageable) {
        return followRepository
                .findFollowers(userId, pageable)
                .map(userMapper::toResponse);
    }
}
