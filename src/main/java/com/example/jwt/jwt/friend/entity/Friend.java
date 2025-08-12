package com.example.jwt.jwt.friend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.example.jwt.jwt.auth.entity.User;

@Entity
public class Friend {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    /* FetchType.LAZY: 지연 로딩을 의미합니다. 
    즉, 해당 엔티티가 실제로 사용될 때까지 데이터베이스에서 조회하지 않습니다. */
    private User requester; // 친구 신청을 보낸 사람

    @ManyToOne(fetch = FetchType.LAZY)
    private User target; // 친구 신청을 받은 사람

    @Enumerated(EnumType.STRING)
    private FriendStatus status;

    private LocalDateTime createdAt;

    // getter, setter
    public Long getId() { return id; }
    public User getRequester() { return requester; }
    public void setRequester(User requester) { this.requester = requester; }
    public User getTarget() { return target; }
    public void setTarget(User target) { this.target = target; }
    public FriendStatus getStatus() { return status; }
    public void setStatus(FriendStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
} 