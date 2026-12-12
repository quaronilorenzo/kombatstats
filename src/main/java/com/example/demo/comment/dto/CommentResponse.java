package com.example.demo.comment.dto;

import java.time.Instant;

public record CommentResponse(
        Long id,
        Long postId,
        Long authorId,
        Long parentCommentId,
        String body,
        Instant createdAt
) {}
