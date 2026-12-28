package com.example.demo.postlike.repository;

import com.example.demo.postlike.entity.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    boolean existsByPostIdAndUserId(Long postId, Long userId);

    Optional<PostLike> findByPostIdAndUserId(Long postId, Long userId);

    long countByPostId(Long postId);

    List<PostLike> findByUserIdOrderByCreatedAtDesc(Long userId);

    long deleteByPostIdAndUserId(Long postId, Long userId);

}
 