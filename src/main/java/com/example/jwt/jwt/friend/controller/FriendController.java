package com.example.jwt.jwt.friend.controller;

import com.example.jwt.jwt.friend.dto.FriendRequestDto;
import com.example.jwt.jwt.friend.dto.FriendResponseDto;
import com.example.jwt.jwt.friend.dto.UserSearchDto;
import com.example.jwt.jwt.friend.entity.Friend;
import com.example.jwt.jwt.friend.service.FriendService;
import com.example.jwt.jwt.auth.entity.User;
import com.example.jwt.jwt.auth.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/friends")
@CrossOrigin(origins = "*")
public class FriendController {
    
    private final FriendService friendService;
    private final UserRepository userRepository;
    
    public FriendController(FriendService friendService, UserRepository userRepository) {
        this.friendService = friendService;
        this.userRepository = userRepository;
    }
    
    // 친구 신청
    @PostMapping("/request")
    public ResponseEntity<?> requestFriend(@RequestBody FriendRequestDto requestDto, 
                                         Authentication authentication) {
        try {
            User requester = userRepository.findByUsername(authentication.getName()).orElseThrow();
            User target = userRepository.findByUsername(requestDto.getTargetUsername()).orElseThrow();
            
            Friend friend = friendService.requestFriend(requester, target);
            return ResponseEntity.ok().body("친구 신청이 완료되었습니다.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 친구 수락
    @PostMapping("/accept/{requesterUsername}")
    public ResponseEntity<?> acceptFriend(@PathVariable String requesterUsername,
                                        Authentication authentication) {
        try {
            User requester = userRepository.findByUsername(requesterUsername).orElseThrow();
            User target = userRepository.findByUsername(authentication.getName()).orElseThrow();
            
            Friend friend = friendService.acceptFriend(requester, target);
            return ResponseEntity.ok().body("친구 요청을 수락했습니다.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 친구 거절
    @PostMapping("/reject/{requesterUsername}")
    public ResponseEntity<?> rejectFriend(@PathVariable String requesterUsername,
                                        Authentication authentication) {
        try {
            User requester = userRepository.findByUsername(requesterUsername).orElseThrow();
            User target = userRepository.findByUsername(authentication.getName()).orElseThrow();
            
            Friend friend = friendService.rejectFriend(requester, target);
            return ResponseEntity.ok().body("친구 요청을 거절했습니다.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 친구 차단
    @PostMapping("/block/{targetUsername}")
    public ResponseEntity<?> blockFriend(@PathVariable String targetUsername,
                                       Authentication authentication) {
        try {
            User blocker = userRepository.findByUsername(authentication.getName()).orElseThrow();
            User target = userRepository.findByUsername(targetUsername).orElseThrow();
            
            Friend friend = friendService.blockFriend(blocker, target);
            return ResponseEntity.ok().body("사용자를 차단했습니다.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 친구 삭제
    @DeleteMapping("/delete/{targetUsername}")
    public ResponseEntity<?> deleteFriend(@PathVariable String targetUsername,
                                        Authentication authentication) {
        try {
            User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
            User target = userRepository.findByUsername(targetUsername).orElseThrow();
            
            friendService.deleteFriend(currentUser, target);
            return ResponseEntity.ok().body("친구가 삭제되었습니다.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 사용자 검색 (친구 신청용)
    @GetMapping("/search")
    public ResponseEntity<?> searchUsers(@RequestParam String username,
                                       Authentication authentication) {
        try {
            User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
            
            // 현재 사용자를 제외하고 username으로 검색
            List<User> users = userRepository.findByUsernameContainingIgnoreCaseAndIdNot(username, currentUser.getId());
            
            return ResponseEntity.ok().body(users.stream()
                    .map(user -> {
                        UserSearchDto dto = new UserSearchDto();
                        dto.setUsername(user.getUsername());
                        return dto;
                    })
                    .collect(Collectors.toList()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 내 친구 목록 조회 (수락된 친구들)
    @GetMapping("/accepted")
    public ResponseEntity<?> getAcceptedFriends(Authentication authentication) {
        try {
            User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
            List<Friend> friends = friendService.getAcceptedFriends(currentUser);
            
            List<FriendResponseDto> responseDtos = friends.stream()
                    .map(friend -> {
                        FriendResponseDto dto = new FriendResponseDto();
                        dto.setId(friend.getId());
                        dto.setStatus(friend.getStatus());
                        dto.setCreatedAt(friend.getCreatedAt());
                        
                        // 내가 신청한 건지, 받은 건지 구분
                        if (friend.getRequester().getId().equals(currentUser.getId())) {
                            dto.setUsername(friend.getTarget().getUsername());
                            dto.setRequester(true);
                        } else {
                            dto.setUsername(friend.getRequester().getUsername());
                            dto.setRequester(false);
                        }
                        
                        return dto;
                    })
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok().body(responseDtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 내가 보낸 친구 신청 목록
    @GetMapping("/sent-requests")
    public ResponseEntity<?> getSentFriendRequests(Authentication authentication) {
        try {
            User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
            List<Friend> requests = friendService.getSentFriendRequests(currentUser);
            
            List<FriendResponseDto> responseDtos = requests.stream()
                    .map(friend -> {
                        FriendResponseDto dto = new FriendResponseDto();
                        dto.setId(friend.getId());
                        dto.setUsername(friend.getTarget().getUsername());
                        dto.setStatus(friend.getStatus());
                        dto.setCreatedAt(friend.getCreatedAt());
                        dto.setRequester(true);
                        return dto;
                    })
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok().body(responseDtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 내가 받은 친구 신청 목록
    @GetMapping("/received-requests")
    public ResponseEntity<?> getReceivedFriendRequests(Authentication authentication) {
        try {
            User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
            List<Friend> requests = friendService.getReceivedFriendRequests(currentUser);
            
            List<FriendResponseDto> responseDtos = requests.stream()
                    .map(friend -> {
                        FriendResponseDto dto = new FriendResponseDto();
                        dto.setId(friend.getId());
                        dto.setUsername(friend.getRequester().getUsername());
                        dto.setStatus(friend.getStatus());
                        dto.setCreatedAt(friend.getCreatedAt());
                        dto.setRequester(false);
                        return dto;
                    })
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok().body(responseDtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
} 