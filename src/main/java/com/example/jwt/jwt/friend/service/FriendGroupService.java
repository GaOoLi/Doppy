package com.example.jwt.jwt.friend.service;

import com.example.jwt.jwt.friend.entity.FriendGroup;
import com.example.jwt.jwt.auth.entity.User;
import com.example.jwt.jwt.friend.repository.FriendGroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FriendGroupService {
    private final FriendGroupRepository friendGroupRepository;

    public FriendGroupService(FriendGroupRepository friendGroupRepository) {
        this.friendGroupRepository = friendGroupRepository;
    }

    // 그룹 생성
    @Transactional
    public FriendGroup createGroup(User owner, String name) {
        FriendGroup group = new FriendGroup();
        group.setOwner(owner);
        group.setName(name);
        return friendGroupRepository.save(group);
    }

    // 내 그룹 전체 조회
    public List<FriendGroup> findByOwner(User owner) {
        return friendGroupRepository.findByOwner(owner);
    }

    // 그룹 ID로 조회
    public FriendGroup findById(Long groupId) {
        return friendGroupRepository.findById(groupId).orElse(null);
    }

    // 그룹 삭제
    @Transactional
    public void deleteGroup(Long groupId) {
        friendGroupRepository.deleteById(groupId);
    }
}
