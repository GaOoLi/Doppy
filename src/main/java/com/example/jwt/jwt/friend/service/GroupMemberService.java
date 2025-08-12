package com.example.jwt.jwt.friend.service;

import com.example.jwt.jwt.friend.entity.GroupMember;
import com.example.jwt.jwt.friend.entity.FriendGroup;
import com.example.jwt.jwt.auth.entity.User;
import com.example.jwt.jwt.friend.repository.GroupMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class GroupMemberService {
    private final GroupMemberRepository groupMemberRepository;

    public GroupMemberService(GroupMemberRepository groupMemberRepository) {
        this.groupMemberRepository = groupMemberRepository;
    }

    // 그룹에 친구 추가
    @Transactional
    public GroupMember addMember(FriendGroup group, User member) {
        GroupMember gm = new GroupMember();
        gm.setGroup(group);
        gm.setMember(member);
        return groupMemberRepository.save(gm);
    }

    // 그룹 멤버 전체 조회
    public List<GroupMember> findByGroup(FriendGroup group) {
        return groupMemberRepository.findByGroup(group);
    }

    // 그룹에서 멤버 삭제
    @Transactional
    public void removeMember(Long groupMemberId) {
        groupMemberRepository.deleteById(groupMemberId);
    }

    // 특정 그룹에 특정 사용자가 멤버인지 확인
    public boolean isMemberOfGroup(FriendGroup group, User member) {
        return groupMemberRepository.existsByGroupAndMember(group, member);
    }

    // 특정 그룹에서 특정 사용자 삭제
    @Transactional
    public void removeMemberByGroupAndMember(FriendGroup group, Long memberId) {
        // 해당 그룹의 멤버 중에서 특정 사용자 찾기
        List<GroupMember> groupMembers = groupMemberRepository.findByGroup(group);
        for (GroupMember gm : groupMembers) {
            if (gm.getMember().getId().equals(memberId)) {
                groupMemberRepository.delete(gm);
                return;
            }
        }
        throw new IllegalStateException("해당 사용자가 그룹의 멤버가 아닙니다.");
    }
} 