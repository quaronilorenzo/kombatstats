package com.example.demo.comment.dto;

import java.time.Instant;
import java.util.List;

public record CommentTreeResponse(
        Long id,
        Long authorId,
        String body,
        Instant createdAt,
        List<CommentTreeResponse> replies
) {
    public CommentTreeResponse {
        replies = replies == null ? List.of() : List.copyOf(replies);
    }
}
