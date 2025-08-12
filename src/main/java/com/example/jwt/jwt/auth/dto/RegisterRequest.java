package com.example.jwt.jwt.auth.dto;

/**
 * 사용자 등록 요청을 위한 DTO 클래스
 * 클라이언트로부터 받은 등록 정보를 담는 객체
 */
public class RegisterRequest {
    
    private String username;
    private String password;
    private String role;
    private String alias;
    // 기본 생성자
    public RegisterRequest() {}
    
    // 매개변수 생성자
    public RegisterRequest(String username, String password, String role, String alias) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.alias = alias;
    }
    
    // Getter와 Setter
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getAlias() {
        return alias;
    }
    
    public void setAlias(String alias) {
        this.alias = alias;
    }
    
    @Override
    public String toString() {
        return "RegisterRequest{" +
                "username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", role='" + role + '\'' +
                ", alias='" + alias + '\'' +
                '}';
    }
} 