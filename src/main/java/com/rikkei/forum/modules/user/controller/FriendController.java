package com.rikkei.forum.modules.user.controller;

import com.rikkei.forum.modules.user.dto.request.SendFriendRequestDto;
import com.rikkei.forum.modules.user.dto.response.FriendRequestResponse;
import com.rikkei.forum.modules.user.dto.response.FriendResponse;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.user.service.service.FriendService;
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

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/friends")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class FriendController {
    private final FriendService friendService;

    @GetMapping("/pending")
    public ResponseEntity<List<FriendRequestResponse>> getPending(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(friendService.getPendingRequests(userId));
    }

    @GetMapping
    public ResponseEntity<Page<UserResponse>> getMyFriends(
            @AuthenticationPrincipal Long userId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(friendService.getListOfFriends(userId, pageable));
    }

    @PostMapping("/request")
    public ResponseEntity<FriendRequestResponse> sendRequest(@RequestBody SendFriendRequestDto dto, @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(friendService.sendRequest(userId, dto.receiverId()));
    }

    @PostMapping("/accept/{id}")
    public ResponseEntity<FriendRequestResponse> accept(@PathVariable Long id,
                                    @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(friendService.acceptRequest(userId, id));
    }

    @PostMapping("/reject/{id}")
    public ResponseEntity<FriendRequestResponse> reject(@PathVariable Long id,
                                                        @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(friendService.rejectRequest(userId, id));
    }

    @PostMapping("/unfriend/{canceler}")
    public ResponseEntity<String> unfriend(@AuthenticationPrincipal Long id, @PathVariable Long canceler) {
        friendService.cancelFriend(id, canceler);
        return ResponseEntity.ok("Đã hủy bạn bè");
    }
}
