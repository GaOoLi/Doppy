package com.example.jwt.jwt.friend.service;

import com.example.jwt.jwt.friend.entity.Post;
import com.example.jwt.jwt.friend.entity.Visibility;
import com.example.jwt.jwt.friend.entity.FriendGroup;
import com.example.jwt.jwt.auth.entity.User;
import com.example.jwt.jwt.friend.repository.PostRepository;
import com.example.jwt.jwt.friend.repository.FriendGroupRepository;
import com.example.jwt.jwt.friend.repository.GroupMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final FriendGroupRepository friendGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final FriendService friendService;
    
    public PostService(PostRepository postRepository, 
                      FriendGroupRepository friendGroupRepository,
                      GroupMemberRepository groupMemberRepository,
                      FriendService friendService) {
        this.postRepository = postRepository;
        this.friendGroupRepository = friendGroupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.friendService = friendService;
    }
    
    // 글 작성
    @Transactional
    public Post createPost(User author, String title, String content, 
                          Visibility visibility, List<Long> visibleGroupIds) {
        Post post = new Post();
        post.setAuthor(author);
        post.setTitle(title);
        post.setContent(content);
        post.setVisibility(visibility);
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());
        
        // 그룹별 공개 설정
        if (visibility == Visibility.GROUP_ONLY && visibleGroupIds != null) {
            List<FriendGroup> groups = friendGroupRepository.findAllById(visibleGroupIds);
            post.setVisibleGroups(groups);
        }
        
        return postRepository.save(post);
    }
    
    // 글 수정
    @Transactional
    public Post updatePost(Long postId, String title, String content, 
                          Visibility visibility, List<Long> visibleGroupIds) {
        Post post = postRepository.findById(postId).orElseThrow();
        post.setTitle(title);
        post.setContent(content);
        post.setVisibility(visibility);
        post.setUpdatedAt(LocalDateTime.now());
        
        if (visibility == Visibility.GROUP_ONLY && visibleGroupIds != null) {
            List<FriendGroup> groups = friendGroupRepository.findAllById(visibleGroupIds);
            post.setVisibleGroups(groups);
        }
        
        return postRepository.save(post);
    }
    
    // 글 삭제
    @Transactional
    public void deletePost(Long postId) {
        postRepository.deleteById(postId);
    }
    
    // 내 글 목록 조회
    public List<Post> getMyPosts(User author) {
        return postRepository.findByAuthor(author);
    }
    
    // 공개범위에 따른 글 조회 (필터링)
    public List<Post> getVisiblePosts(User currentUser) {
        List<Post> allPosts = postRepository.findAll();
        
        return allPosts.stream()
                .filter(post -> canViewPost(post, currentUser))
                .collect(Collectors.toList());
    }
    
    // 글을 볼 수 있는지 확인
    private boolean canViewPost(Post post, User currentUser) {
        // 본인이 작성한 글은 항상 볼 수 있음
        if (post.getAuthor().getId().equals(currentUser.getId())) {
            return true;
        }
        
        switch (post.getVisibility()) {
            case PUBLIC:
                return true;
            case PRIVATE:
                return false;
            case FRIENDS:
                return friendService.isFriend(post.getAuthor(), currentUser);
            case GROUP_ONLY:
                return isInVisibleGroups(post, currentUser);
            default:
                return false;
        }
    }
    
    // 그룹별 공개 글에서 현재 사용자가 해당 그룹에 속하는지 확인
    private boolean isInVisibleGroups(Post post, User currentUser) {
        if (post.getVisibleGroups() == null) {
            return false;
        }
        
        for (FriendGroup group : post.getVisibleGroups()) {
            // 현재 사용자가 해당 그룹의 멤버인지 확인
            if (groupMemberRepository.existsByGroupAndMember(group, currentUser)) {
                return true;
            }
        }
        return false;
    }
} 