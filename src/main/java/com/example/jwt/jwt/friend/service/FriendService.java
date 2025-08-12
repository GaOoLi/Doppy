package com.example.jwt.jwt.friend.service;

import com.example.jwt.jwt.friend.entity.Friend;
import com.example.jwt.jwt.friend.entity.FriendStatus;
import com.example.jwt.jwt.auth.entity.User;
import com.example.jwt.jwt.auth.service.UserService;
import com.example.jwt.jwt.friend.repository.FriendRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FriendService {
    private final FriendRepository friendRepository;
    private final UserService userService;

    public FriendService(FriendRepository friendRepository, UserService userService) {
        this.friendRepository = friendRepository;
        this.userService = userService;
    }

    // 친구 신청
    @Transactional
    public Friend requestFriend(User requester, User target) {
        if (!friendRepository.existsByRequesterAndTarget(requester, target)) {
            Friend friend = new Friend();
            friend.setRequester(requester);
            friend.setTarget(target);
            friend.setStatus(FriendStatus.REQUESTED);
            friend.setCreatedAt(LocalDateTime.now());
            return friendRepository.save(friend);
        }
        throw new IllegalStateException("이미 친구 요청이 존재합니다.");
    }

    // 친구 수락
    @Transactional
    public Friend acceptFriend(User requester, User target) {
        Optional<Friend> opt = friendRepository.findByRequesterAndTarget(requester, target);
        if (opt.isPresent() && opt.get().getStatus() == FriendStatus.REQUESTED) {
            Friend friend = opt.get();
            friend.setStatus(FriendStatus.ACCEPTED);
            
            // 친구 수락 시 양쪽 사용자의 친구 수 증가
            userService.incrementFriendCount(requester.getUsername());
            userService.incrementFriendCount(target.getUsername());
            
            return friendRepository.save(friend);
        }
        throw new IllegalStateException("수락할 친구 요청이 없습니다.");
    }

    // 친구 거절
    @Transactional
    public Friend rejectFriend(User requester, User target) {
        Optional<Friend> opt = friendRepository.findByRequesterAndTarget(requester, target);
        if (opt.isPresent() && opt.get().getStatus() == FriendStatus.REQUESTED) {
            Friend friend = opt.get();
            friend.setStatus(FriendStatus.REJECTED);
            return friendRepository.save(friend);
        }
        throw new IllegalStateException("거절할 친구 요청이 없습니다.");
    }

    // 친구 차단
    @Transactional
    public Friend blockFriend(User blocker, User target) {
        Friend block = new Friend();
        block.setRequester(blocker);
        block.setTarget(target);
        block.setStatus(FriendStatus.BLOCKED);
        block.setCreatedAt(LocalDateTime.now());
        return friendRepository.save(block);
    }
    
    // 친구 삭제 (차단과는 다른 개념)
    @Transactional
    public void deleteFriend(User user1, User user2) {
        // 양방향 친구 관계 확인 및 삭제
        Optional<Friend> relation1 = friendRepository.findByRequesterAndTargetAndStatus(user1, user2, FriendStatus.ACCEPTED);
        Optional<Friend> relation2 = friendRepository.findByRequesterAndTargetAndStatus(user2, user1, FriendStatus.ACCEPTED);
        
        if (relation1.isPresent()) {
            friendRepository.delete(relation1.get());
            // 친구 삭제 시 양쪽 사용자의 친구 수 감소
            userService.decrementFriendCount(user1.getUsername());
            userService.decrementFriendCount(user2.getUsername());
        } else if (relation2.isPresent()) {
            friendRepository.delete(relation2.get());
            // 친구 삭제 시 양쪽 사용자의 친구 수 감소
            userService.decrementFriendCount(user1.getUsername());
            userService.decrementFriendCount(user2.getUsername());
        } else {
            throw new IllegalStateException("삭제할 친구 관계가 없습니다.");
        }
    }

    // 친구 관계 확인
    public boolean isFriend(User user1, User user2) {
        return friendRepository.existsByRequesterAndTargetAndStatus(user1, user2, FriendStatus.ACCEPTED);
    }
    
    // 내 친구 목록 조회 (수락된 친구들_상태 = accepted)
    public List<Friend> getAcceptedFriends(User user) {
        List<Friend> sentRequests = friendRepository.findByRequesterAndStatus(user, FriendStatus.ACCEPTED);
        List<Friend> receivedRequests = friendRepository.findByTargetAndStatus(user, FriendStatus.ACCEPTED);
        
        // 두 리스트를 합쳐서 반환
        sentRequests.addAll(receivedRequests);
        return sentRequests;
    }
    
    // 내가 보낸 친구 신청 목록
    public List<Friend> getSentFriendRequests(User user) {
        return friendRepository.findByRequesterAndStatus(user, FriendStatus.REQUESTED);
    }
    
    // 내가 받은 친구 신청 목록
    public List<Friend> getReceivedFriendRequests(User user) {
        return friendRepository.findByTargetAndStatus(user, FriendStatus.REQUESTED);
    }
    
    // 모든 친구 관계 조회 (모든 상태)
    public List<Friend> getAllFriendRelations(User user) {
        List<Friend> sentRequests = friendRepository.findByRequester(user);
        List<Friend> receivedRequests = friendRepository.findByTarget(user);
        
        // 두 리스트를 합쳐서 반환
        sentRequests.addAll(receivedRequests);
        return sentRequests;
    }
} 