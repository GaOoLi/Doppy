package com.example.jwt.jwt.friend.repository;

import com.example.jwt.jwt.friend.entity.FriendGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import com.example.jwt.jwt.auth.entity.User;

public interface FriendGroupRepository extends JpaRepository<FriendGroup, Long> {
    // 그룹 이름으로 조회
    List<FriendGroup> findByName(String name);
    
    // 특정 사용자가 만든 그룹 조회
    List<FriendGroup> findByOwner(User owner);
    
    // 그룹 이름에 특정 단어가 포함된 그룹 조회
    List<FriendGroup> findByNameContaining(String keyword);
} 