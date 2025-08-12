package com.example.jwt.jwt.auth.config;

import com.example.jwt.jwt.auth.repository.UserRepository;
import com.example.jwt.jwt.auth.service.JwtAuthenticationFilter;
import com.example.jwt.jwt.auth.service.JwtService;
import com.example.jwt.jwt.auth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;

import java.util.Arrays;

/**
 * Spring Security 설정 클래스
 * JWT 기반 인증을 위한 보안 설정을 담당
 * 
 * 주요 설정:
 * - CSRF 비활성화 (JWT는 stateless이므로 불필요)
 * - 세션 관리 정책 (STATELESS)
 * - URL별 접근 권한 설정
 * - JWT 필터 등록
 * - 비밀번호 인코더 설정
 * - 인증 제공자 설정
 */
@Configuration  // Spring 설정 클래스임을 명시
@EnableWebSecurity  // Spring Security 웹 보안 활성화
public class SecurityConfig {
    
    /**
     * JWT 토큰 검증을 위한 필터
     * 순환 참조를 방지하기 위해 직접 생성
     */
    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Spring Security 필터 체인 설정
     * HTTP 요청에 대한 보안 규칙을 정의
     * 
     * @param http HttpSecurity 객체
     * @return SecurityFilterChain 설정된 보안 필터 체인
     * @throws Exception 설정 중 발생할 수 있는 예외
     */
    @Bean  // Spring이 이 메서드의 반환값을 빈으로 등록
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF 보호 비활성화 (JWT는 stateless이므로 불필요)
            .csrf(csrf -> csrf.disable())
            // CORS 설정 활성화
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            // H2 콘솔을 위한 프레임 옵션 비활성화 (최신 방식 사용)
            .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
            
            // URL별 접근 권한 설정
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()    // 인증 관련 URL은 모든 사용자 접근 허용
                .requestMatchers("/api/public/**").permitAll()  // 공개 URL은 모든 사용자 접근 허용
                .requestMatchers("/h2-console/**").permitAll()  // H2 콘솔 접근 허용
                .requestMatchers("/error").permitAll()          // 에러 페이지 접근 허용
                .anyRequest().authenticated()                   // 그 외 모든 요청은 인증 필요
            )
            
            // 세션 관리 정책 설정
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)  // 세션을 생성하지 않음 (JWT 사용)
            )
            
            // 인증 제공자 설정
            .authenticationProvider(authenticationProvider())
            
            // JWT 필터를 UsernamePasswordAuthenticationFilter 이전에 추가
            .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    /**
     * CORS 설정
     * 모든 도메인에서의 요청을 허용하도록 설정
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
    
    /**
     * 비밀번호 암호화를 위한 인코더 설정
     * BCrypt 알고리즘을 사용하여 비밀번호를 안전하게 암호화
     * 
     * @return BCryptPasswordEncoder 인스턴스
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * 인증 제공자 설정
     * 사용자 정보 조회 방식과 비밀번호 검증 방식을 설정
     * 
     * @return DaoAuthenticationProvider 설정된 인증 제공자
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService());  // 사용자 정보 조회 서비스 설정
        authProvider.setPasswordEncoder(passwordEncoder());      // 비밀번호 인코더 설정
        return authProvider;
    }
    
    /**
     * 사용자 서비스 생성
     * 순환 참조를 방지하기 위해 직접 생성
     * 
     * @return UserService 사용자 서비스
     */
    @Bean
    public UserService userService() {
        return new UserService(userRepository, passwordEncoder());
    }
    
    /**
     * JWT 인증 필터 생성
     * 순환 참조를 방지하기 위해 직접 생성
     * 
     * @return JwtAuthenticationFilter JWT 인증 필터
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtService, userService());
    }
    
    /**
     * 인증 관리자 설정
     * Spring Security의 인증 처리를 담당
     * 
     * @param config AuthenticationConfiguration 객체
     * @return AuthenticationManager 인증 관리자
     * @throws Exception 설정 중 발생할 수 있는 예외
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
} 