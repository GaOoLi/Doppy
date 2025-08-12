package com.example.jwt.jwt.friend.dto;

import com.example.jwt.jwt.friend.entity.Visibility;
import lombok.Data;
import java.util.List;

@Data
public class PostRequestDto {
    private String title;
    private String content;
    private Visibility visibility;
    private List<Long> visibleGroupIds; // 그룹 ID 목록
} 