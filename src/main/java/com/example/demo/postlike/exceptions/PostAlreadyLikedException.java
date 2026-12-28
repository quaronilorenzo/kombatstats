package com.example.demo.postlike.exceptions;

public class PostAlreadyLikedException extends RuntimeException {
    public PostAlreadyLikedException(Long postId, Long userId) {
        super("User " + userId + " already liked post " + postId);
    }
}
