package com.example.jwt.jwt.auth.service;

import com.example.jwt.jwt.auth.entity.User;
import com.example.jwt.jwt.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 사용자 관련 비즈니스 로직을 처리하는 서비스 클래스
 * Spring Security의 UserDetailsService를 구현하여 인증에 필요한 사용자 정보를 제공
 * 사용자 생성, 조회 등의 기능을 담당
 */
@Service
public class UserService implements UserDetailsService {
    
    /**
     * 사용자 데이터 접근을 위한 리포지토리
     * Spring이 자동으로 UserRepository 구현체를 주입
     */
    private final UserRepository userRepository;
    
    /**
     * 비밀번호 암호화를 위한 인코더
     * BCrypt 알고리즘을 사용하여 비밀번호를 안전하게 암호화
     */
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 생성자 주입을 통한 의존성 주입
     * 순환 참조를 방지하기 위해 생성자 주입 사용
     * 
     * @param userRepository 사용자 리포지토리
     * @param passwordEncoder 비밀번호 인코더
     */
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    /**
     * Spring Security에서 사용자 인증 시 호출되는 메서드
     * 사용자명으로 사용자를 찾아 UserDetails 객체로 반환
     * 
     * @param username 찾을 사용자명
     * @return 사용자 정보 (UserDetails 인터페이스 구현체)
     * @throws UsernameNotFoundException 사용자를 찾을 수 없을 때 발생
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));
    }
    
    /**
     * 새로운 사용자를 생성하는 메서드
     * 비밀번호를 암호화하여 저장하고, 중복 사용자명 검사 수행
     * 
     * @param username 사용자명 (로그인 ID)
     * @param password 평문 비밀번호 (암호화되어 저장됨)
     * @param role 사용자 역할 (USER, ADMIN 등)
     * @return 생성된 사용자 정보
     * @throws RuntimeException 이미 존재하는 사용자명일 때 발생
     */
    public User createUser(String username, String password, String role, String alias) {
        // 사용자명 중복 검사
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("이미 존재하는 사용자명입니다: " + username);
        }
        
        // 새로운 사용자 객체 생성
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));  // 비밀번호 암호화
        user.setRole(role);
        user.setAlias(alias);
        
        // 데이터베이스에 저장하고 반환
        return userRepository.save(user);
    }
    
    /**
     * 사용자의 친구 수를 업데이트하는 메서드
     * 
     * @param username 친구 수를 업데이트할 사용자의 사용자명
     * @param friendCount 새로운 친구 수
     * @return 업데이트된 사용자 정보
     * @throws RuntimeException 사용자를 찾을 수 없을 때 발생
     */
    public User updateFriendCount(String username, Integer friendCount) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다: " + username));
        
        user.setFriendCount(friendCount);
        return userRepository.save(user);
    }
    
    /**
     * 사용자의 친구 수를 증가시키는 메서드
     * 
     * @param username 친구 수를 증가시킬 사용자의 사용자명
     * @return 업데이트된 사용자 정보
     * @throws RuntimeException 사용자를 찾을 수 없을 때 발생
     */
    public User incrementFriendCount(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다: " + username));
        
        Integer currentCount = user.getFriendCount() != null ? user.getFriendCount() : 0;
        user.setFriendCount(currentCount + 1);
        return userRepository.save(user);
    }
    
    /**
     * 사용자의 친구 수를 감소시키는 메서드
     * 
     * @param username 친구 수를 감소시킬 사용자의 사용자명
     * @return 업데이트된 사용자 정보
     * @throws RuntimeException 사용자를 찾을 수 없을 때 발생
     */
    public User decrementFriendCount(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다: " + username));
        
        Integer currentCount = user.getFriendCount() != null ? user.getFriendCount() : 0;
        user.setFriendCount(Math.max(0, currentCount - 1)); // 음수가 되지 않도록 보장
        return userRepository.save(user);
    }
    
    /**
     * 사용자의 자기소개를 업데이트하는 메서드
     * 
     * @param username 자기소개를 업데이트할 사용자의 사용자명
     * @param selfIntroduction 새로운 자기소개 내용
     * @return 업데이트된 사용자 정보
     * @throws RuntimeException 사용자를 찾을 수 없을 때 발생
     */
    public User updateSelfIntroduction(String username, String selfIntroduction) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다: " + username));
        
        user.setSelfIntroduction(selfIntroduction);
        return userRepository.save(user);
    }
} 