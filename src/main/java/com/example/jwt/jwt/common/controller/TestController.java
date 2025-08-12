package com.example.jwt.jwt.common.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * JWT 인증 테스트를 위한 REST 컨트롤러
 * 다양한 권한 레벨의 API 엔드포인트를 제공하여 JWT 인증이 올바르게 작동하는지 테스트
 * 
 * 주요 기능:
 * - GET /api/public/hello: 인증 없이 접근 가능한 공개 API
 * - GET /api/private/hello: 인증된 사용자만 접근 가능한 API
 * - GET /api/admin/hello: 관리자 권한이 필요한 API (현재는 모든 인증된 사용자 접근 가능)
 */
@RestController  // REST API 컨트롤러임을 명시
@RequestMapping("/api")  // 기본 URL 경로 설정
@CrossOrigin(origins = "*")  // 모든 도메인에서의 CORS 요청 허용
public class TestController {
    
    /**
     * 공개 API 엔드포인트
     * 인증 없이 누구나 접근 가능한 테스트용 API
     * 
     * HTTP 요청 예시:
     * GET /api/public/hello
     * 
     * HTTP 응답 예시:
     * "안녕하세요! 이 엔드포인트는 인증이 필요하지 않습니다."
     * 
     * @return 공개 메시지
     */
    @GetMapping("/public/hello")  // GET 요청을 /api/public/hello 경로로 매핑
    public ResponseEntity<String> publicHello() {
        return ResponseEntity.ok("안녕하세요! 이 엔드포인트는 인증이 필요하지 않습니다.");
    }
    
    /**
     * 인증 필요 API 엔드포인트
     * JWT 토큰이 유효한 인증된 사용자만 접근 가능한 API
     * 
     * HTTP 요청 예시:
     * GET /api/private/hello
     * Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
     * 
     * HTTP 응답 예시:
     * "안녕하세요 user123님! 이 엔드포인트는 인증이 필요합니다."
     * 
     * @return 인증된 사용자에게 보내는 개인화된 메시지
     */
    @GetMapping("/private/hello")  // GET 요청을 /api/private/hello 경로로 매핑
    public ResponseEntity<String> privateHello() {
        // Spring Security 컨텍스트에서 현재 인증된 사용자 정보 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();  // 인증된 사용자명 추출
        
        return ResponseEntity.ok("안녕하세요 " + username + "님! 이 엔드포인트는 인증이 필요합니다.");
    }
    
    /**
     * 관리자 권한 API 엔드포인트 (현재는 모든 인증된 사용자 접근 가능)
     * 향후 관리자 권한 검증 로직을 추가할 수 있는 API
     * 
     * HTTP 요청 예시:
     * GET /api/admin/hello
     * Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
     * 
     * HTTP 응답 예시:
     * "안녕하세요 admin님! 이 엔드포인트는 관리자 권한이 필요합니다."
     * 
     * @return 관리자에게 보내는 메시지
     */
    @GetMapping("/admin/hello")  // GET 요청을 /api/admin/hello 경로로 매핑
    public ResponseEntity<String> adminHello() {
        // Spring Security 컨텍스트에서 현재 인증된 사용자 정보 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();  // 인증된 사용자명 추출
        
        return ResponseEntity.ok("안녕하세요 " + username + "님! 이 엔드포인트는 관리자 권한이 필요합니다.");
    }
} 