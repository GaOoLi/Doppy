package com.example.jwt.jwt.friend.controller;

import com.example.jwt.jwt.friend.dto.FriendGroupRequestDto;
import com.example.jwt.jwt.friend.entity.FriendGroup;
import com.example.jwt.jwt.friend.service.FriendGroupService;
import com.example.jwt.jwt.friend.service.GroupMemberService;
import com.example.jwt.jwt.friend.service.FriendService;
import com.example.jwt.jwt.auth.entity.User;
import com.example.jwt.jwt.auth.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.example.jwt.jwt.friend.entity.GroupMember;

@RestController
@RequestMapping("/api/groups")
@CrossOrigin(origins = "*")
public class FriendGroupController {
    
    private final FriendGroupService friendGroupService;
    private final GroupMemberService groupMemberService;
    private final FriendService friendService;
    private final UserRepository userRepository;
    
    public FriendGroupController(FriendGroupService friendGroupService, 
                               GroupMemberService groupMemberService,
                               FriendService friendService,
                               UserRepository userRepository) {
        this.friendGroupService = friendGroupService;
        this.groupMemberService = groupMemberService;
        this.friendService = friendService;
        this.userRepository = userRepository;
    }
    
    // 그룹 생성
    @PostMapping
    public ResponseEntity<?> createGroup(@RequestBody FriendGroupRequestDto requestDto,
                                       Authentication authentication) {
        try {
            User owner = userRepository.findByUsername(authentication.getName()).orElseThrow();
            FriendGroup group = friendGroupService.createGroup(owner, requestDto.getName());
            return ResponseEntity.ok().body("그룹이 생성되었습니다: " + group.getName());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 내 그룹 목록 조회
    @GetMapping
    public ResponseEntity<?> getMyGroups(Authentication authentication) {
        try {
            User owner = userRepository.findByUsername(authentication.getName()).orElseThrow();
            List<FriendGroup> groups = friendGroupService.findByOwner(owner);
            return ResponseEntity.ok().body(groups);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 그룹에 멤버 추가
    @PostMapping("/{groupId}/members")
    public ResponseEntity<?> addMemberToGroup(@PathVariable Long groupId,
                                            @RequestBody AddMemberRequestDto requestDto,
                                            Authentication authentication) {
        try {
            User owner = userRepository.findByUsername(authentication.getName()).orElseThrow();
            User member = userRepository.findByUsername(requestDto.getMemberUsername()).orElseThrow();
            
            // 그룹이 존재하는지 확인
            FriendGroup group = friendGroupService.findById(groupId);
            if (group == null) {
                return ResponseEntity.badRequest().body("그룹을 찾을 수 없습니다.");
            }
            
            // 그룹 소유자인지 확인
            if (!group.getOwner().getId().equals(owner.getId())) {
                return ResponseEntity.badRequest().body("그룹 소유자만 멤버를 추가할 수 있습니다.");
            }
            
            // 친구 관계인지 확인
            if (!friendService.isFriend(owner, member)) {
                return ResponseEntity.badRequest().body("친구 관계가 아닌 사용자는 그룹에 초대할 수 없습니다.");
            }
            
            // 이미 멤버인지 확인
            if (groupMemberService.isMemberOfGroup(group, member)) {
                return ResponseEntity.badRequest().body("이미 그룹의 멤버입니다.");
            }
            
            groupMemberService.addMember(group, member);
            return ResponseEntity.ok().body("멤버가 그룹에 추가되었습니다: " + member.getUsername());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 그룹에서 멤버 삭제
    @DeleteMapping("/{groupId}/members/{memberId}")
    public ResponseEntity<?> removeMemberFromGroup(@PathVariable Long groupId,
                                                 @PathVariable Long memberId,
                                                 Authentication authentication) {
        try {
            User owner = userRepository.findByUsername(authentication.getName()).orElseThrow();
            
            // 그룹이 존재하는지 확인
            FriendGroup group = friendGroupService.findById(groupId);
            if (group == null) {
                return ResponseEntity.badRequest().body("그룹을 찾을 수 없습니다.");
            }
            
            // 그룹 소유자인지 확인
            if (!group.getOwner().getId().equals(owner.getId())) {
                return ResponseEntity.badRequest().body("그룹 소유자만 멤버를 삭제할 수 있습니다.");
            }
            
            groupMemberService.removeMemberByGroupAndMember(group, memberId);
            return ResponseEntity.ok().body("멤버가 그룹에서 삭제되었습니다.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 그룹 멤버 목록 조회
    @GetMapping("/{groupId}/members")
    public ResponseEntity<?> getGroupMembers(@PathVariable Long groupId,
                                           Authentication authentication) {
        try {
            User owner = userRepository.findByUsername(authentication.getName()).orElseThrow();
            
            // 그룹이 존재하는지 확인
            FriendGroup group = friendGroupService.findById(groupId);
            if (group == null) {
                return ResponseEntity.badRequest().body("그룹을 찾을 수 없습니다.");
            }
            
            // 그룹 소유자인지 확인
            if (!group.getOwner().getId().equals(owner.getId())) {
                return ResponseEntity.badRequest().body("그룹 소유자만 멤버 목록을 조회할 수 있습니다.");
            }
            
            List<GroupMember> members = groupMemberService.findByGroup(group);
            return ResponseEntity.ok().body(members);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 그룹 삭제
    @DeleteMapping("/{groupId}")
    public ResponseEntity<?> deleteGroup(@PathVariable Long groupId,
                                       Authentication authentication) {
        try {
            friendGroupService.deleteGroup(groupId);
            return ResponseEntity.ok().body("그룹이 삭제되었습니다.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 멤버 추가 요청 DTO
    public static class AddMemberRequestDto {
        private String memberUsername;
        
        public String getMemberUsername() {
            return memberUsername;
        }
        
        public void setMemberUsername(String memberUsername) {
            this.memberUsername = memberUsername;
        }
    }
} 