package com.example.jwt.jwt.auth.controller;

import com.example.jwt.jwt.auth.entity.User;
import com.example.jwt.jwt.auth.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 사용자 정보 관리를 위한 컨트롤러
 * 친구 수 조회 등의 기능을 제공
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    /**
     * 현재 사용자의 친구 수를 조회하는 API
     * 친구 수는 친구 관계 변경에 따라 자동으로 계산됨
     * 
     * @param authentication 현재 인증된 사용자 정보
     * @return 친구 수 정보
     */
    @GetMapping("/friend-count")
    public ResponseEntity<?> getFriendCount(Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = (User) userService.loadUserByUsername(username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("username", user.getUsername());
            response.put("friendCount", user.getFriendCount() != null ? user.getFriendCount() : 0);
            
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * 현재 사용자의 자기소개를 저장하는 API
     * 
     * @param request 자기소개 내용이 담긴 요청 객체
     * @param authentication 현재 인증된 사용자 정보
     * @return 저장 결과
     */
    @PutMapping("/self-introduction")
    public ResponseEntity<?> updateSelfIntroduction(@RequestBody Map<String, Object> request,
                                                  Authentication authentication) {
        try {
            String username = authentication.getName();
            String selfIntroduction = (String) request.get("selfIntroduction");
            
            if (selfIntroduction == null) {
                return ResponseEntity.badRequest().body("자기소개 내용을 입력해주세요.");
            }
            
            // 자기소개 길이 제한 (예: 500자)
            if (selfIntroduction.length() > 500) {
                return ResponseEntity.badRequest().body("자기소개는 500자 이하여야 합니다.");
            }
            
            User updatedUser = userService.updateSelfIntroduction(username, selfIntroduction);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "자기소개가 저장되었습니다.");
            response.put("username", updatedUser.getUsername());
            response.put("selfIntroduction", updatedUser.getSelfIntroduction());
            
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * 현재 사용자의 자기소개를 조회하는 API
     * 
     * @param authentication 현재 인증된 사용자 정보
     * @return 자기소개 정보
     */
    @GetMapping("/self-introduction")
    public ResponseEntity<?> getSelfIntroduction(Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = (User) userService.loadUserByUsername(username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("username", user.getUsername());
            response.put("selfIntroduction", user.getSelfIntroduction() != null ? user.getSelfIntroduction() : "");
            
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * 특정 사용자의 자기소개를 조회하는 API (공개용)
     * 
     * @param username 조회할 사용자의 사용자명
     * @return 자기소개 정보
     */
    @GetMapping("/{username}/self-introduction")
    public ResponseEntity<?> getOtherUserSelfIntroduction(@PathVariable String username) {
        try {
            User user = (User) userService.loadUserByUsername(username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("username", user.getUsername());
            response.put("selfIntroduction", user.getSelfIntroduction() != null ? user.getSelfIntroduction() : "");
            
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
