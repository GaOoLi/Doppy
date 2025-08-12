package com.example.jwt.jwt.friend.repository;

import com.example.jwt.jwt.friend.entity.GroupMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import com.example.jwt.jwt.friend.entity.FriendGroup;
import com.example.jwt.jwt.auth.entity.User;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    // 특정 그룹의 멤버들 조회
    List<GroupMember> findByGroup(FriendGroup group);
    
    // 특정 사용자가 속한 그룹들 조회
    List<GroupMember> findByMember(User member);
    
    // 특정 그룹의 멤버 수 조회
    long countByGroup(FriendGroup group);
    
    // 특정 그룹에 특정 사용자가 멤버인지 확인
    boolean existsByGroupAndMember(FriendGroup group, User member);
} 