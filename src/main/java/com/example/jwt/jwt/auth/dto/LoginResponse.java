package com.example.jwt.jwt.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 로그인 응답을 위한 데이터 전송 객체 (DTO)
 * 서버에서 클라이언트로 로그인 성공 시 JWT 토큰과 사용자 정보를 전송
 */
@Data  // Lombok 어노테이션: getter, setter, toString, equals, hashCode 자동 생성
@AllArgsConstructor  // Lombok 어노테이션: 모든 필드를 매개변수로 받는 생성자 자동 생성
public class LoginResponse {
    /**
     * JWT 토큰 문자열
     * 클라이언트는 이 토큰을 Authorization 헤더에 "Bearer {token}" 형태로 포함시켜 요청
     */
    private String token;
    
    /**
     * 토큰 타입 (일반적으로 "Bearer" 사용)
     * HTTP Authorization 헤더에서 토큰 앞에 붙는 접두사
     */
    private String type = "Bearer";
    
    /**
     * 로그인한 사용자의 사용자명
     */
    private String username;
} 