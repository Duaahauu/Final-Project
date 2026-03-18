package com.rikkei.forum.modules.user.service.impl;

import com.rikkei.forum.common.enums.FriendRequestStatus;
import com.rikkei.forum.common.mapper.FriendRequestMapper;
import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.user.dto.request.AcceptRejectFriendDto;
import com.rikkei.forum.modules.user.dto.request.SendFriendRequestDto;
import com.rikkei.forum.modules.user.dto.response.FriendRequestResponse;
import com.rikkei.forum.modules.user.entity.FriendRequest;
import com.rikkei.forum.modules.user.entity.User;
import com.rikkei.forum.modules.user.repository.FriendRepository;
import com.rikkei.forum.modules.user.repository.FriendRequestRepository;
import com.rikkei.forum.modules.user.repository.UserRepository;
import com.rikkei.forum.modules.user.service.service.FriendService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FriendServiceImpl implements FriendService {

    private final FriendRepository friendRepository;
    private final FriendRequestRepository requestRepository;
    private final UserRepository userRepository;

    private final FriendRequestMapper friendRequestMapper;

    @Override
    public FriendRequestResponse sendRequest(SendFriendRequestDto request) {
        Long senderId = request.senderId();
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

        return friendRequestMapper.toResponse(requestRepository.save(friendRequest));
    }

    @Override
    public FriendRequestResponse acceptRequest(AcceptRejectFriendDto acceptRequest) {
        return null;
    }

    @Override
    public FriendRequestResponse rejectRequest(AcceptRejectFriendDto rejectRequest) {
        return null;
    }

    // helper
    private Pair<User, User> normalize(User u1, User u2) {
        return u1.getId() < u2.getId()
                ? Pair.of(u1, u2)
                : Pair.of(u2, u1);
    }
}
