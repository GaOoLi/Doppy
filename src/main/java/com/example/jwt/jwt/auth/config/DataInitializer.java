package com.example.jwt.jwt.auth.config;

import com.example.jwt.jwt.auth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 애플리케이션 시작 시 초기 데이터를 생성하는 클래스
 * Spring Boot의 CommandLineRunner 인터페이스를 구현하여 애플리케이션 시작 후 자동 실행
 * 
 * 주요 기능:
 * - 기본 사용자 계정 생성 (admin, user)
 * - 테스트용 더미 사용자 계정 생성
 * - 개발/테스트 환경에서 사용할 수 있는 초기 데이터 제공
 * 
 * 실행 시점: Spring Boot 애플리케이션이 완전히 시작된 후
 */
@Component  // Spring이 이 클래스를 컴포넌트 빈으로 등록
public class DataInitializer implements CommandLineRunner {
    
    /**
     * 사용자 관련 비즈니스 로직을 처리하는 서비스
     */
    @Autowired
    private UserService userService;
    
    /**
     * 애플리케이션 시작 후 실행되는 메서드
     * 초기 사용자 계정을 생성하여 개발/테스트 환경에서 바로 사용할 수 있도록 함
     * 
     * @param args 명령행 인수 (사용하지 않음)
     * @throws Exception 초기화 중 발생할 수 있는 예외
     */
    @Override
    public void run(String... args) throws Exception {
        // 초기 사용자 생성
        try {
            // 관리자 계정 생성 (사용자명: admin, 비밀번호: admin123, 역할: ADMIN)
            userService.createUser("admin", "admin123", "ADMIN", "admin");
            
            // 일반 사용자 계정 생성 (사용자명: user, 비밀번호: user123, 역할: USER)
            userService.createUser("user", "user123", "USER", "user");
            
            // 테스트용 더미 사용자 계정들 생성
            userService.createUser("testuser1", "password123", "USER", "testuser1");
            userService.createUser("testuser2", "password123", "USER", "testuser2");
            userService.createUser("testuser3", "password123", "USER", "testuser3");
            userService.createUser("gaooli", "password123", "USER", "배회장장");
            userService.createUser("affection-jh", "password123", "USER", "정왕자자");
            userService.createUser("homunoy", "password123", "USER", "총무무현");
            userService.createUser("swimn_", "password123", "USER", "수최양양");
            userService.createUser("jang.jaebin", "shusi1625@", "USER", "장쩜재빈빈");
            userService.createUser("kimkijea7619", "password123", "USER", "기김재재재");
            
        } catch (Exception e) {
            // 이미 사용자가 존재하는 경우 (애플리케이션 재시작 시)
            System.out.println("사용자가 이미 존재합니다: " + e.getMessage());
        }
    }
} 