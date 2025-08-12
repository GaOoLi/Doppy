package com.example.jwt.jwt.auth.controller;

import com.example.jwt.jwt.auth.dto.LoginRequest;
import com.example.jwt.jwt.auth.dto.LoginResponse;
import com.example.jwt.jwt.auth.dto.RegisterRequest;
import com.example.jwt.jwt.auth.entity.User;
import com.example.jwt.jwt.auth.service.AuthService;
import com.example.jwt.jwt.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 인증 관련 HTTP 요청을 처리하는 REST 컨트롤러
 * 로그인, 회원가입 등의 인증 API 엔드포인트를 제공
 * 
 * 주요 기능:
 * - POST /api/auth/login: 사용자 로그인
 * - POST /api/auth/register: 사용자 회원가입
 * - GET /api/auth/users/{username}: 사용자 정보 조회
 * - GET /api/auth/dummy-users: 더미 사용자 목록 조회
 */
@RestController  // REST API 컨트롤러임을 명시
@RequestMapping("/api/auth")  // 기본 URL 경로 설정
@CrossOrigin(origins = "*")  // 모든 도메인에서의 CORS 요청 허용
public class AuthController {
    
    /**
     * 인증 관련 비즈니스 로직을 처리하는 서비스
     */
    @Autowired
    private AuthService authService;
    
    /**
     * 사용자 정보를 조회하는 리포지토리
     */
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 사용자 로그인 API
     * 사용자명과 비밀번호를 받아 인증을 수행하고 JWT 토큰을 반환
     * 
     * HTTP 요청 예시:
     * POST /api/auth/login
     * Content-Type: application/json
     * {
     *   "username": "user123",
     *   "password": "password123"
     * }
     * 
     * HTTP 응답 예시:
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "type": "Bearer",
     *   "username": "user123"
     * }
     * 
     * @param loginRequest 로그인 요청 정보 (사용자명, 비밀번호)
     * @return 로그인 성공 시 JWT 토큰과 사용자 정보, 실패 시 에러 응답
     */
    @PostMapping("/login")  // POST 요청을 /api/auth/login 경로로 매핑
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        // AuthService를 통해 로그인 처리
        LoginResponse response = authService.login(loginRequest);
        return ResponseEntity.ok(response);  // HTTP 200 OK와 함께 응답 반환
    }
    
    /**
     * 사용자 회원가입 API
     * 새로운 사용자를 생성하고 등록
     * 
     * HTTP 요청 예시:
     * POST /api/auth/register
     * Content-Type: application/json
     * {
     *   "username": "newuser",
     *   "password": "newpass",
     *   "role": "USER"
     * }
     * 
     * HTTP 응답 예시:
     * {
     *   "id": 3,
     *   "username": "newuser",
     *   "password": "$2a$10$...",
     *   "role": "USER"
     * }
     * 
     * @param registerRequest 등록 요청 정보 (사용자명, 비밀번호, 역할)
     * @return 생성된 사용자 정보
     */
    @PostMapping("/register")  // POST 요청을 /api/auth/register 경로로 매핑
    public ResponseEntity<User> register(@RequestBody RegisterRequest registerRequest) {
        // AuthService를 통해 회원가입 처리
        User user = authService.register(
            registerRequest.getUsername(), 
            registerRequest.getPassword(), 
            registerRequest.getRole() != null ? registerRequest.getRole() : "USER",
            registerRequest.getAlias() != null ? registerRequest.getAlias() : "alias"
        );
        return ResponseEntity.ok(user);  // HTTP 200 OK와 함께 응답 반환
    }
    
    /**
     * 사용자 정보 조회 API
     * 사용자명으로 사용자 정보를 조회
     * 
     * HTTP 요청 예시:
     * GET /api/auth/users/{username}
     * Authorization: Bearer {token}
     * 
     * HTTP 응답 예시:
     * {
     *   "id": 1,
     *   "username": "user123",
     *   "role": "USER"
     * }
     * 
     * @param username 조회할 사용자명
     * @return 사용자 정보
     */
    @GetMapping("/users/{username}")
    public ResponseEntity<User> getUserByUsername(@PathVariable String username) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user != null) {
            // 비밀번호는 제외하고 반환
            user.setPassword(null);
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
} 