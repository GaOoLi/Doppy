package com.example.jwt.jwt.friend.entity;

import jakarta.persistence.*;
import com.example.jwt.jwt.auth.entity.User;
import java.time.LocalDateTime;
import java.util.List;

@Entity
public class Post {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User author;

    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    private Visibility visibility;

    @ManyToMany
    private List<FriendGroup> visibleGroups;

    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;

    // getter, setter
    public Long getId() { return id; }
    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Visibility getVisibility() { return visibility; }
    public void setVisibility(Visibility visibility) { this.visibility = visibility; }
    public List<FriendGroup> getVisibleGroups() { return visibleGroups; }
    public void setVisibleGroups(List<FriendGroup> visibleGroups) { this.visibleGroups = visibleGroups; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
} 