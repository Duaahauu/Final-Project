package com.rikkei.forum.modules.user.service.impl;

import com.rikkei.forum.common.enums.FriendRequestStatus;
import com.rikkei.forum.common.mapper.FriendMapper;
import com.rikkei.forum.common.mapper.UserMapper;
import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.user.dto.request.SendFriendRequestDto;
import com.rikkei.forum.modules.user.dto.response.FriendRequestResponse;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.user.entity.Friend;
import com.rikkei.forum.modules.user.entity.FriendRequest;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.user.repository.FriendRepository;
import com.rikkei.forum.modules.user.repository.FriendRequestRepository;
import com.rikkei.forum.modules.user.repository.UserRepository;
import com.rikkei.forum.modules.user.service.service.FriendService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FriendServiceImpl implements FriendService {

    private final FriendRepository friendRepository;
    private final FriendRequestRepository requestRepository;
    private final UserRepository userRepository;

    private final FriendMapper friendMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public FriendRequestResponse sendRequest(Long senderId, SendFriendRequestDto request) {
        Long receiverId = request.receiverId();
        if (senderId.equals(receiverId)) {
            // cannot add yourself
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }

        User sender = userRepository.findById(senderId).orElseThrow(
                () -> new ApiException(ErrorCode.USER_NOT_FOUND)
        );
        User receiver = userRepository.findById(receiverId).orElseThrow(
                () -> new ApiException(ErrorCode.USER_NOT_FOUND)
        );

        // normalize
        Pair<User, User> pair = normalize(sender, receiver);
        Long u1 = pair.getFirst().getId();
        Long u2 = pair.getSecond().getId();

        if (friendRepository.existsByUser1IdAndUser2Id(u1, u2)) {
            // already friend
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }

        boolean pending =
                requestRepository.existsBySenderIdAndReceiverIdAndStatus(senderId, receiverId, FriendRequestStatus.PENDING)
                        || requestRepository.existsBySenderIdAndReceiverIdAndStatus(receiverId, senderId, FriendRequestStatus.PENDING);

        if (pending) {
            // already pending
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }

        FriendRequest friendRequest = FriendRequest.builder()
                .sender(sender)
                .receiver(receiver)
                .status(FriendRequestStatus.PENDING)
                .build();

        return friendMapper.toFRResponse(requestRepository.save(friendRequest));
    }

    @Override
    @Transactional
    public FriendRequestResponse acceptRequest(Long senderId, Long requestId) {
        FriendRequest request = requestRepository.findById(requestId)
                // request not found
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_REQUEST));

        if (!request.getReceiver().getId().equals(senderId)) {
            // no permission
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }

        if (request.getStatus() != FriendRequestStatus.PENDING) {
            // already processed
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }

        User sender = request.getSender();
        User receiver = request.getReceiver();

        // normalize
        Pair<User, User> pair = normalize(sender, receiver);

        if (!friendRepository.existsByUser1IdAndUser2Id(
                pair.getFirst().getId(),
                pair.getSecond().getId()
        )) {
            Friend friend = Friend.builder()
                    .user1(pair.getFirst())
                    .user2(pair.getSecond())
                    .build();

            friendRepository.save(friend);
        }

        request.setStatus(FriendRequestStatus.ACCEPTED);
        request.setRespondedAt(LocalDateTime.now());

        requestRepository.save(request);

        return friendMapper.toFRResponse(request);
    }

    @Override
    @Transactional
    public FriendRequestResponse rejectRequest(Long senderId, Long requestId) {
        FriendRequest request = requestRepository.findById(requestId)
                // request not found
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_REQUEST));

        if (!request.getReceiver().getId().equals(senderId)) {
            // no permission
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }

        if (request.getStatus() != FriendRequestStatus.PENDING) {
            // already processed
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }

        request.setStatus(FriendRequestStatus.REJECTED);
        request.setRespondedAt(LocalDateTime.now());

        requestRepository.save(request);

        return friendMapper.toFRResponse(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendRequestResponse> getPendingRequests(Long userId) {
        return requestRepository
                .findByReceiverIdAndStatus(userId, FriendRequestStatus.PENDING)
                .stream()
                .map(friendMapper::toFRResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getListOfFriends(Long userId) {
        return friendRepository
                .findByUser1IdOrUser2Id(userId, userId)
                .stream()
                .map(f -> f.getUser1().getId().equals(userId) ? f.getUser2() : f.getUser1())
                .map(userMapper::toResponse)
                .toList();
    }

    // helper

    // Chuẩn hóa thứ tự user
    // Đảm bảo rằng quan hệ bạn bè là duy nhất và không bị trùng theo thứ tự.
    private Pair<User, User> normalize(User u1, User u2) {
        return u1.getId() < u2.getId()
                ? Pair.of(u1, u2)
                : Pair.of(u2, u1);
    }
}
