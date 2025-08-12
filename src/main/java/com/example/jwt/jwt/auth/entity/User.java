package com.example.jwt.jwt.auth.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Collection;
import java.util.List;

/**
 * 사용자 정보를 담는 엔티티 클래스
 * Spring Security의 UserDetails 인터페이스를 구현하여 인증/인가에 사용
 * JPA를 통해 데이터베이스와 매핑됨
 */
@Entity  // JPA 엔티티임을 명시
@Table(name = "users")  // 데이터베이스 테이블명 지정
@Data  // Lombok 어노테이션: getter, setter, toString, equals, hashCode 자동 생성
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User implements UserDetails {
    
    /**
     * 사용자 고유 ID (Primary Key)
     * 데이터베이스에서 자동으로 생성되는 값
     */
    @Id  // Primary Key임을 명시
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // 자동 증가 전략 사용
    private Long id;
    
    /**
     * 사용자명 (로그인 ID)
     * 중복되지 않아야 하며, null이 될 수 없음
     */
    @Column(unique = true, nullable = false)  // 유니크 제약조건, null 불허
    private String username;
    
    /**
     * 암호화된 비밀번호
     * BCrypt로 암호화되어 저장됨
     */
    @Column(nullable = false)  // null 불허
    private String password;
    
    /**
     * 사용자 역할 (USER, ADMIN 등)
     * Spring Security에서 권한 관리에 사용
     */
    @Column(nullable = false)  // null 불허
    private String role = "USER";  // 기본값은 USER
    
    /**
     * 사용자 ID (표시용)
     * 실제 로그인 ID와는 별개로 사용자에게 보여지는 ID
     */
    @Column(unique = true)
    private String alias;
    
    /**
     * 자기소개
     * 사용자가 자신에 대해 작성하는 소개글
     */
    @Column(columnDefinition = "TEXT")
    private String selfIntroduction;
    
    /**
     * 친구 수
     * 현재 사용자의 친구 수를 저장
     */
    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer friendCount = 0;
    
    /**
     * 프로필 이미지 URL
     * 사용자의 프로필 사진 경로
     */
    @Column
    private String profileImageUrl;
    
    /**
     * Spring Security에서 사용자의 권한 목록을 반환
     * "ROLE_" 접두사를 붙여서 Spring Security 형식에 맞춤
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }
    
    /**
     * 계정이 만료되지 않았는지 확인
     * true: 만료되지 않음, false: 만료됨
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;  // 항상 만료되지 않음으로 설정
    }
    
    /**
     * 계정이 잠기지 않았는지 확인
     * true: 잠기지 않음, false: 잠김
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;  // 항상 잠기지 않음으로 설정
    }
    
    /**
     * 비밀번호가 만료되지 않았는지 확인
     * true: 만료되지 않음, false: 만료됨
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;  // 항상 만료되지 않음으로 설정
    }
    
    /**
     * 계정이 활성화되어 있는지 확인
     * true: 활성화됨, false: 비활성화됨
     */
    @Override
    public boolean isEnabled() {
        return true;  // 항상 활성화됨으로 설정
    }
} 