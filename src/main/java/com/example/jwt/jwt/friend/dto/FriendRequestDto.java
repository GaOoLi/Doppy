package com.example.jwt.jwt.friend.dto;

import lombok.Data;

@Data
public class FriendRequestDto {
    private String targetUsername; // 친구 신청할 대상의 username
} 