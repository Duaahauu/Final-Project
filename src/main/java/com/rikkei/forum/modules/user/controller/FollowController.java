package com.rikkei.forum.modules.user.controller;

import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.user.service.service.FollowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/follow")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class FollowController {
    private final FollowService followService;

    @PostMapping("/{id}")
    ResponseEntity<String> follow(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        followService.followUser(userId, id);
        return ResponseEntity.ok("Followed");
    }

    @GetMapping("/following")
    ResponseEntity<Page<UserResponse>> getFollowing(
            @AuthenticationPrincipal Long userId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(followService.getFollowings(userId, pageable));
    }

    @GetMapping("/followers")
    public ResponseEntity<?> getFollowers(
            @AuthenticationPrincipal Long userId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(
                followService.getFollowers(userId, pageable)
        );
    }

    @DeleteMapping("/{id}")
    ResponseEntity<String> unfollow(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        followService.unfollowUser(userId, id);
        return ResponseEntity.ok("Unfollowed");
    }
}
