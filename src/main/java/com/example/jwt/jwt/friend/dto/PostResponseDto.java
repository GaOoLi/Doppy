package com.example.jwt.jwt.friend.dto;

import com.example.jwt.jwt.friend.entity.Visibility;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostResponseDto {
    private Long id;
    private String authorUsername;
    private String title;
    private String content;
    private Visibility visibility;
    private List<String> visibleGroupNames; // 그룹 이름 목록
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
} 