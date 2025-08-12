package com.example.jwt.jwt.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT (JSON Web Token) 관련 작업을 처리하는 서비스 클래스
 * 토큰 생성, 검증, 파싱 등의 기능을 제공
 * 
 * JWT 구조:
 * - Header: 토큰 타입과 서명 알고리즘 정보
 * - Payload: 사용자 정보, 만료시간 등 (Claims)
 * - Signature: 토큰의 무결성을 보장하는 서명
 */
@Service  // Spring이 이 클래스를 서비스 빈으로 등록
public class JwtService {
    
    /**
     * JWT 서명에 사용할 비밀키
     * application.properties에서 설정하거나 기본값 사용
     * Base64로 인코딩된 256비트 키
     */
    @Value("${jwt.secret:404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970}")
    private String secretKey;
    
    /**
     * JWT 토큰의 만료 시간 (밀리초)
     * 기본값: 24시간 (86400000ms)
     */
    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration;
    
    /**
     * JWT 토큰에서 사용자명을 추출하는 메서드
     * 
     * @param token JWT 토큰 문자열
     * @return 토큰에 포함된 사용자명
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    /**
     * JWT 토큰에서 특정 클레임(정보)을 추출하는 제네릭 메서드
     * 
     * @param token JWT 토큰 문자열
     * @param claimsResolver 클레임을 추출하는 함수 (예: Claims::getSubject, Claims::getExpiration)
     * @return 추출된 클레임 값
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * 사용자 정보로 JWT 토큰을 생성하는 메서드
     * 
     * @param userDetails 사용자 상세 정보
     * @return 생성된 JWT 토큰 문자열
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }
    
    /**
     * 추가 클레임과 사용자 정보로 JWT 토큰을 생성하는 메서드
     * 
     * @param extraClaims 추가로 포함할 클레임들 (예: 역할, 권한 등)
     * @param userDetails 사용자 상세 정보
     * @return 생성된 JWT 토큰 문자열
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }
    
    /**
     * JWT 토큰을 실제로 생성하는 내부 메서드
     * 
     * @param extraClaims 추가 클레임들
     * @param userDetails 사용자 정보
     * @param expiration 만료 시간
     * @return 생성된 JWT 토큰
     */
    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration
    ) {
        return Jwts
                .builder()  // JWT 빌더 시작
                .claims(extraClaims)  // 추가 클레임 설정
                .subject(userDetails.getUsername())  // 주체(사용자명) 설정
                .issuedAt(new Date(System.currentTimeMillis()))  // 발급 시간 설정
                .expiration(new Date(System.currentTimeMillis() + expiration))  // 만료 시간 설정
                .signWith(getSigningKey())  // 서명 키로 서명
                .compact();  // 토큰 생성 완료
    }
    
    /**
     * JWT 토큰이 유효한지 검증하는 메서드
     * 
     * @param token 검증할 JWT 토큰
     * @param userDetails 토큰과 비교할 사용자 정보
     * @return 토큰이 유효하면 true, 아니면 false
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }
    
    /**
     * JWT 토큰이 만료되었는지 확인하는 메서드
     * 
     * @param token 확인할 JWT 토큰
     * @return 만료되었으면 true, 아니면 false
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    
    /**
     * JWT 토큰에서 만료 시간을 추출하는 메서드
     * 
     * @param token JWT 토큰
     * @return 토큰의 만료 시간
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    /**
     * JWT 토큰에서 모든 클레임을 추출하는 메서드
     * 
     * @param token JWT 토큰
     * @return 토큰에 포함된 모든 클레임
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    
    /**
     * Base64로 인코딩된 비밀키를 SecretKey 객체로 변환하는 메서드
     * 
     * @return 서명에 사용할 SecretKey 객체
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

}