package com.example.jwt.jwt.friend.repository;

import com.example.jwt.jwt.friend.entity.Post;
import com.example.jwt.jwt.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByAuthor(User author);
} 