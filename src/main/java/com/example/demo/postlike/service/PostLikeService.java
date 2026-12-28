package com.example.demo.postlike.service;

import com.example.demo.post.entity.Post;
import com.example.demo.post.service.PostService;
import com.example.demo.postlike.dto.PostLikeRequest;
import com.example.demo.postlike.entity.PostLike;
import com.example.demo.postlike.repository.PostLikeRepository;
import com.example.demo.user.entity.User;
import com.example.demo.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostLikeService {
    private final PostLikeRepository postLikeRepository;

    private final PostService postService;

    private final UserService userService;

    public PostLikeService(PostLikeRepository postLikeRepository, PostService postService, UserService userService) {
        this.postLikeRepository = postLikeRepository;
        this.postService = postService;
        this.userService = userService;
    }

    // Idempotent on purpose: liking a post that is already liked is not an error, it just
    // leaves the state as it is (one like per user and post) and still answers 204.
    // Networks retry and users double-tap, so the same request can arrive twice: applying it
    // twice must have the same effect as applying it once, otherwise the retry would fail
    // with a 409 even though the like the client wanted is already in place.
    @Transactional
    public void addLike(PostLikeRequest postLikeRequest, Long userId) {
        Post post = postService.getPostById(postLikeRequest.postId());
        User user = userService.getUserById(userId);
        if(postLikeRepository.findByPostIdAndUserId(postLikeRequest.postId(), userId).isEmpty()){
            postLikeRepository.save(new PostLike(post, user));
        }
    }

    @Transactional
    public void unlikePost(Long postId, Long userId) {
        postService.getPostById(postId);
        userService.getUserById(userId);
        postLikeRepository.deleteByPostIdAndUserId(postId, userId);
    }
}
