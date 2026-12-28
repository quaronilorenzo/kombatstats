package com.example.demo.postlike.controller;

import com.example.demo.postlike.dto.PostLikeRequest;
import com.example.demo.postlike.service.PostLikeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("postlikes")
@RestController
public class PostLikeController {
    private final PostLikeService postLikeService;

    public PostLikeController(PostLikeService postLikeService) {
        this.postLikeService = postLikeService;
    }

    @PostMapping("/addlike")
    ResponseEntity<Void> addLike(@RequestBody @Valid PostLikeRequest postLikeRequest, @AuthenticationPrincipal(errorOnInvalidType = true) Long userId){
        postLikeService.addLike(postLikeRequest, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/removelike")
    ResponseEntity<Void> unlikePost(@RequestParam Long postId, @AuthenticationPrincipal(errorOnInvalidType = true) Long userId){
        postLikeService.unlikePost(postId, userId);
        return ResponseEntity.noContent().build();
    }
}
