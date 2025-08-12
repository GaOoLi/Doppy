package com.example.jwt.jwt.friend.repository;

import com.example.jwt.jwt.friend.entity.Friend;
import com.example.jwt.jwt.friend.entity.FriendStatus;
import com.example.jwt.jwt.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FriendRepository extends JpaRepository<Friend, Long> {
    boolean existsByRequesterAndTarget(User requester, User target);
    boolean existsByRequesterAndTargetAndStatus(User requester, User target, FriendStatus status);
    Optional<Friend> findByRequesterAndTarget(User requester, User target);
    Optional<Friend> findByRequesterAndTargetAndStatus(User requester, User target, FriendStatus status);
    
    // 내가 신청한 친구 관계들
    List<Friend> findByRequester(User requester);
    
    // 나에게 신청한 친구 관계들
    List<Friend> findByTarget(User target);
    
    // 특정 상태의 친구 관계들 (내가 신청한 것)
    List<Friend> findByRequesterAndStatus(User requester, FriendStatus status);
    
    // 특정 상태의 친구 관계들 (나에게 신청한 것)
    List<Friend> findByTargetAndStatus(User target, FriendStatus status);
} 