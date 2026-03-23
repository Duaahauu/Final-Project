package com.rikkei.forum.modules.user.service.impl;

import com.rikkei.forum.common.enums.FriendRequestStatus;
import com.rikkei.forum.common.mapper.FriendMapper;
import com.rikkei.forum.common.mapper.UserMapper;
import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.user.dto.response.FriendRequestResponse;
import com.rikkei.forum.modules.user.dto.response.UserResponse;
import com.rikkei.forum.modules.user.entity.Follow;
import com.rikkei.forum.modules.user.entity.Friend;
import com.rikkei.forum.modules.user.entity.FriendRequest;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.user.repository.FollowRepository;
import com.rikkei.forum.modules.user.repository.FriendRepository;
import com.rikkei.forum.modules.user.repository.FriendRequestRepository;
import com.rikkei.forum.modules.user.repository.UserRepository;
import com.rikkei.forum.modules.user.service.service.FriendService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FriendServiceImpl implements FriendService {

    private final FriendRepository friendRepository;
    private final FriendRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final FollowRepository followRepository;

    private final FriendMapper friendMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public FriendRequestResponse sendRequest(Long senderId, Long receiverId) {
        log.info("Người dùng ID: {} đang gửi yêu cầu kết bạn đến người dùng ID: {}", senderId, receiverId);
        if (senderId.equals(receiverId)) {
            log.warn("Người dùng ID: {} đang cố gắng kết bạn với bản thân!!!", senderId);
            throw new ApiException(ErrorCode.USER_FRIEND_SELF_ADDED);
        }

        User sender = userRepository.findById(senderId).orElseThrow(
                () -> {
                    log.warn("Không tìm thấy người dùng ID: {}", senderId);
                    return new ApiException(ErrorCode.USER_NOT_FOUND);
                }
        );
        User receiver = userRepository.findById(receiverId).orElseThrow(
                () -> {
                    log.warn("Không tìm thấy người dùng ID: {}", receiverId);
                    return new ApiException(ErrorCode.USER_NOT_FOUND);
                }
        );

        // normalize
        Pair<User, User> pair = normalize(sender, receiver);
        Long u1 = pair.getFirst().getId();
        Long u2 = pair.getSecond().getId();

        if (friendRepository.existsByUser1IdAndUser2Id(u1, u2)) {
            log.warn("Người dùng ID: {} đã kết bạn với người dùng ID: {}!!!", senderId, receiverId);
            throw new ApiException(ErrorCode.USER_FRIEND_ALREADY_FRIEND);
        }

        boolean pending =
                requestRepository.existsBySenderIdAndReceiverIdAndStatus(senderId, receiverId, FriendRequestStatus.PENDING)
                        || requestRepository.existsBySenderIdAndReceiverIdAndStatus(receiverId, senderId, FriendRequestStatus.PENDING);

        if (pending) {
            log.warn("Người dùng ID: {} đã gửi lời mời kết bạn với người dùng ID: {}!!!", senderId, receiverId);
            throw new ApiException(ErrorCode.USER_FRIEND_ALREADY_PENDING);
        }

        FriendRequest friendRequest = FriendRequest.builder()
                .sender(sender)
                .receiver(receiver)
                .status(FriendRequestStatus.PENDING)
                .build();

        FriendRequestResponse response = friendMapper.toFRResponse(requestRepository.save(friendRequest));
        log.info("Người dùng ID: {} đã gửi lời kết bạn đến Người dùng ID: {} thành công", senderId, receiverId);
        return response;
    }

    @Override
    @Transactional
    public void cancelFriend(Long user1Id, Long user2Id) {
        User user1 = userRepository.findById(user1Id).orElseThrow(
                () -> {
                    log.warn("Không tìm thấy người dùng ID: {}", user1Id);
                    return new ApiException(ErrorCode.USER_NOT_FOUND);
                }
        );
        User user2 = userRepository.findById(user2Id).orElseThrow(
                () -> {
                    log.warn("Không tìm thấy người dùng ID: {}", user2Id);
                    return new ApiException(ErrorCode.USER_NOT_FOUND);
                }
        );

        Pair<User, User> pair = normalize(user1, user2);
        friendRepository.deleteByUser1IdAndUser2Id(
                pair.getFirst().getId(),
                pair.getSecond().getId()
        );

        requestRepository.deleteBySenderIdAndReceiverIdAndStatus(pair.getFirst().getId(), pair.getFirst().getId(), FriendRequestStatus.ACCEPTED);
    }

    @Override
    @Transactional
    public FriendRequestResponse acceptRequest(Long receiverId, Long requestId) {
        log.info("Người dùng ID {} dang chấp nhận kết bạn", receiverId);
        FriendRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy lời mời kết bạn!!!");
                    return new ApiException(ErrorCode.USER_FRIEND_REQUEST_NOT_FOUND);
                });

        if (!request.getReceiver().getId().equals(receiverId)) {
            log.warn("Người dùng ID {} không có quyền thực hiện thao tác!!!", receiverId);
            throw new ApiException(ErrorCode.USER_FRIEND_NOT_OWNER_ACTION);
        }

        if (request.getStatus() != FriendRequestStatus.PENDING) {
            log.warn("Người dùng ID {} đã xử lí yêu cầu kết bạn!!!", receiverId);
            throw new ApiException(ErrorCode.USER_FRIEND_ALREADY_PROCESSED);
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

        followIfNotExists(pair.getFirst().getId(), pair.getSecond().getId());
        followIfNotExists(pair.getSecond().getId(), pair.getFirst().getId());

        requestRepository.save(request);

        FriendRequestResponse response = friendMapper.toFRResponse(request);
        log.info("Người dùng ID {} đã chấp nhận lời mời kết bạn", receiverId);
        return response;
    }

    @Override
    @Transactional
    public FriendRequestResponse rejectRequest(Long receiverId, Long requestId) {
        log.info("Người dùng ID {} đang từ chối lời mời kết bạn!!!", receiverId);
        FriendRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy lời mời kết bạn");
                    return new ApiException(ErrorCode.USER_FRIEND_REQUEST_NOT_FOUND);
                });

        if (!request.getReceiver().getId().equals(receiverId)) {
            log.warn("Người dùng ID {} không có quyền thực hiện thao tác!!!", receiverId);
            throw new ApiException(ErrorCode.USER_FRIEND_NOT_OWNER_ACTION);
        }

        if (request.getStatus() != FriendRequestStatus.PENDING) {
            log.warn("Người dùng ID {} đã xử lí yêu cầu kết bạn!!!", receiverId);
            throw new ApiException(ErrorCode.USER_FRIEND_ALREADY_PROCESSED);
        }

        request.setStatus(FriendRequestStatus.REJECTED);
        request.setRespondedAt(LocalDateTime.now());

        requestRepository.save(request);

        FriendRequestResponse response = friendMapper.toFRResponse(request);
        log.info("Người dùng ID {} đã từ chối lời mời kết bạn", receiverId);
        return response;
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
    public Page<UserResponse> getListOfFriends(Long userId, Pageable pageable) {
        return friendRepository
                .findFriendsByUserId(userId, pageable)
                .map(f -> f.getUser1().getId().equals(userId) ? f.getUser2() : f.getUser1())
                .map(userMapper::toResponse);
    }

    // helper

    // Chuẩn hóa thứ tự user
    // Đảm bảo rằng quan hệ bạn bè là duy nhất và không bị trùng theo thứ tự.
    private Pair<User, User> normalize(User u1, User u2) {
        return u1.getId() < u2.getId()
                ? Pair.of(u1, u2)
                : Pair.of(u2, u1);
    }

    // follow ng dùng đó khi accept friend
    private void followIfNotExists(Long followerId, Long followingId) {
        if (!followRepository.existsByFollowerIdAndFollowingId(followerId, followingId)) {
            Follow follow = Follow.builder()
                    .followerId(followerId)
                    .followingId(followingId)
                    .build();

            followRepository.save(follow);
        }
    }
}
