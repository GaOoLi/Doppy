package com.example.jwt.jwt.friend.dto;

import com.example.jwt.jwt.friend.entity.FriendStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FriendResponseDto {
    private Long id;
    private String username; // 친구의 username
    private FriendStatus status;
    private LocalDateTime createdAt;
    private boolean isRequester; // 내가 신청한 건지, 받은 건지 구분
} 