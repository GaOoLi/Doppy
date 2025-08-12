package com.example.jwt.jwt.auth.repository;

import com.example.jwt.jwt.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 사용자 데이터 접근을 위한 리포지토리 인터페이스
 * Spring Data JPA를 사용하여 데이터베이스 CRUD 작업을 자동으로 구현
 * JpaRepository를 상속받아 기본적인 CRUD 메서드들을 자동으로 제공받음
 */
@Repository  // Spring이 이 인터페이스를 리포지토리 빈으로 등록
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * 사용자명으로 사용자를 찾는 메서드
     * Spring Data JPA가 메서드명을 분석하여 자동으로 쿼리를 생성
     * 
     * @param username 찾을 사용자명
     * @return 사용자가 있으면 User 객체를 담은 Optional, 없으면 빈 Optional
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 사용자명이 존재하는지 확인하는 메서드
     * Spring Data JPA가 메서드명을 분석하여 자동으로 쿼리를 생성
     * 
     * @param username 확인할 사용자명
     * @return 존재하면 true, 없으면 false
     */
    boolean existsByUsername(String username);
    
    /**
     * 사용자명에 특정 문자열이 포함된 사용자들을 검색하는 메서드
     * 특정 사용자 ID를 제외하고 검색
     * 
     * @param username 검색할 사용자명 (부분 일치)
     * @param excludeId 제외할 사용자 ID
     * @return 검색된 사용자 목록
     */
    List<User> findByUsernameContainingIgnoreCaseAndIdNot(String username, Long excludeId);
} 