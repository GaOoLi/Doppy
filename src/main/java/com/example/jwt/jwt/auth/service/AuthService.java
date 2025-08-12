package com.example.jwt.jwt.auth.service;

import com.example.jwt.jwt.auth.dto.LoginRequest;
import com.example.jwt.jwt.auth.dto.LoginResponse;
import com.example.jwt.jwt.auth.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * 인증 관련 비즈니스 로직을 처리하는 서비스 클래스
 * 로그인, 회원가입 등의 인증 기능을 담당
 * Spring Security의 AuthenticationManager를 사용하여 인증 처리
 */
@Service  // Spring이 이 클래스를 서비스 빈으로 등록
public class AuthService {
    
    /**
     * Spring Security의 인증 관리자
     * 사용자명과 비밀번호를 검증하여 인증을 처리
     */
    @Autowired
    private AuthenticationManager authenticationManager;
    
    /**
     * JWT 토큰 생성 및 검증을 담당하는 서비스
     */
    @Autowired
    private JwtService jwtService;
    
    /**
     * 사용자 관련 비즈니스 로직을 처리하는 서비스
     */
    @Autowired
    private UserService userService;
    
    /**
     * 사용자 로그인을 처리하는 메서드
     * 1. 사용자명과 비밀번호로 인증 시도
     * 2. 인증 성공 시 JWT 토큰 생성
     * 3. 토큰과 사용자 정보를 포함한 응답 반환
     * 
     * @param loginRequest 로그인 요청 정보 (사용자명, 비밀번호)
     * @return 로그인 응답 (JWT 토큰, 토큰 타입, 사용자명)
     * @throws AuthenticationException 인증 실패 시 발생
     */
    public LoginResponse login(LoginRequest loginRequest) {
        // Spring Security의 AuthenticationManager를 사용하여 인증 수행
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),  // 사용자명
                        loginRequest.getPassword()   // 비밀번호
                )
        );
        
        // 인증된 사용자 정보 추출
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        
        // JWT 토큰 생성
        String token = jwtService.generateToken(userDetails);
        
        // 로그인 응답 생성 및 반환
        return new LoginResponse(token, "Bearer", userDetails.getUsername());
    }
    
    /**
     * 새로운 사용자 회원가입을 처리하는 메서드
     * 
     * @param username 사용자명 (로그인 ID)
     * @param password 비밀번호
     * @param role 사용자 역할 (기본값: USER)
     * @return 생성된 사용자 정보
     * @throws RuntimeException 이미 존재하는 사용자명일 때 발생
     */
    public User register(String username, String password, String role, String alias) {
        return userService.createUser(username, password, role, alias);
    }
} 