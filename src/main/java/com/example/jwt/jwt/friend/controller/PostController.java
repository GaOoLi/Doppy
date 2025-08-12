package com.example.jwt.jwt.friend.controller;

import com.example.jwt.jwt.friend.dto.PostRequestDto;
import com.example.jwt.jwt.friend.dto.PostResponseDto;
import com.example.jwt.jwt.friend.entity.Post;
import com.example.jwt.jwt.friend.service.PostService;
import com.example.jwt.jwt.auth.entity.User;
import com.example.jwt.jwt.auth.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "*")
public class PostController {
    
    private final PostService postService;
    private final UserRepository userRepository;
    
    public PostController(PostService postService, UserRepository userRepository) {
        this.postService = postService;
        this.userRepository = userRepository;
    }
    
    // 글 작성
    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody PostRequestDto requestDto,
                                      Authentication authentication) {
        try {
            User author = userRepository.findByUsername(authentication.getName()).orElseThrow();
            Post post = postService.createPost(author, requestDto.getTitle(), 
                                             requestDto.getContent(), requestDto.getVisibility(),
                                             requestDto.getVisibleGroupIds());
            return ResponseEntity.ok().body("글이 작성되었습니다.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 글 수정
    @PutMapping("/{postId}")
    public ResponseEntity<?> updatePost(@PathVariable Long postId,
                                      @RequestBody PostRequestDto requestDto,
                                      Authentication authentication) {
        try {
            User author = userRepository.findByUsername(authentication.getName()).orElseThrow();
            Post post = postService.updatePost(postId, requestDto.getTitle(),
                                             requestDto.getContent(), requestDto.getVisibility(),
                                             requestDto.getVisibleGroupIds());
            return ResponseEntity.ok().body("글이 수정되었습니다.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 글 삭제
    @DeleteMapping("/{postId}")
    public ResponseEntity<?> deletePost(@PathVariable Long postId,
                                      Authentication authentication) {
        try {
            postService.deletePost(postId);
            return ResponseEntity.ok().body("글이 삭제되었습니다.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 내 글 목록 조회
    @GetMapping("/my")
    public ResponseEntity<?> getMyPosts(Authentication authentication) {
        try {
            User author = userRepository.findByUsername(authentication.getName()).orElseThrow();
            List<Post> posts = postService.getMyPosts(author);
            return ResponseEntity.ok().body(posts);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 공개범위에 따른 글 목록 조회
    @GetMapping
    public ResponseEntity<?> getVisiblePosts(Authentication authentication) {
        try {
            User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
            List<Post> posts = postService.getVisiblePosts(currentUser);
            return ResponseEntity.ok().body(posts);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
} 