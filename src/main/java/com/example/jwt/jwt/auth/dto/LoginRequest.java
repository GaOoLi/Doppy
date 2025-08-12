package com.example.jwt.jwt.auth.dto;

import lombok.Data;

/**
 * 로그인 요청을 위한 데이터 전송 객체 (DTO)
 * 클라이언트에서 서버로 로그인 정보를 전송할 때 사용
 */
@Data  // Lombok 어노테이션: getter, setter, toString, equals, hashCode 자동 생성
public class LoginRequest {
    /**
     * 사용자 아이디 (이메일 또는 사용자명)
     */
    private String username;
    
    /**
     * 사용자 비밀번호
     */
    private String password;
} 