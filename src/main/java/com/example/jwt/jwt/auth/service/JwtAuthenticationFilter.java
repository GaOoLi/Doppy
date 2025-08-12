package com.example.jwt.jwt.auth.service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 토큰을 검증하는 Spring Security 필터
 * 모든 HTTP 요청에 대해 JWT 토큰을 확인하고, 유효한 토큰이 있으면 인증 정보를 설정
 * OncePerRequestFilter를 상속받아 요청당 한 번만 실행됨
 * 
 * 필터 동작 순서:
 * 1. Authorization 헤더에서 JWT 토큰 추출
 * 2. 토큰에서 사용자명 추출
 * 3. 사용자명으로 사용자 정보 조회
 * 4. 토큰 유효성 검증
 * 5. 유효하면 Spring Security 컨텍스트에 인증 정보 설정
 */
@Component  // Spring이 이 클래스를 컴포넌트 빈으로 등록
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    /**
     * JWT 토큰 생성 및 검증을 담당하는 서비스
     */
    private final JwtService jwtService;
    
    /**
     * 사용자 정보를 조회하는 서비스
     */
    private final UserService userService;
    
    /**
     * 생성자 주입을 통한 의존성 주입
     * 순환 참조를 방지하기 위해 생성자 주입 사용
     * 
     * @param jwtService JWT 서비스
     * @param userService 사용자 서비스
     */
    public JwtAuthenticationFilter(JwtService jwtService, UserService userService) {
        this.jwtService = jwtService;
        this.userService = userService;
    }
    
    /**
     * HTTP 요청을 필터링하는 메서드
     * JWT 토큰을 확인하고 유효한 토큰이 있으면 인증 정보를 설정
     * 
     * @param request HTTP 요청 객체
     * @param response HTTP 응답 객체
     * @param filterChain 다음 필터로 요청을 전달하는 체인
     * @throws ServletException 서블릿 예외
     * @throws IOException 입출력 예외
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        
        // Authorization 헤더에서 JWT 토큰 추출
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;
        
        // Authorization 헤더가 없거나 "Bearer "로 시작하지 않으면 필터 체인 계속 진행
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // "Bearer " 접두사를 제거하여 실제 JWT 토큰 추출
        jwt = authHeader.substring(7);
        
        // JWT 토큰에서 사용자명 추출
        username = jwtService.extractUsername(jwt);
        
        // 사용자명이 존재하고, 아직 인증 정보가 설정되지 않은 경우에만 처리
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 사용자명으로 사용자 정보 조회
            UserDetails userDetails = this.userService.loadUserByUsername(username);
            
            // JWT 토큰 유효성 검증
            if (jwtService.isTokenValid(jwt, userDetails)) {
                // Spring Security 인증 토큰 생성
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,        // 인증된 사용자 정보
                        null,               // 비밀번호 (이미 인증되었으므로 null)
                        userDetails.getAuthorities()  // 사용자 권한 목록
                );
                
                // 요청 세부 정보 설정
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // Spring Security 컨텍스트에 인증 정보 설정
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        // 다음 필터로 요청 전달
        filterChain.doFilter(request, response);
    }
} 