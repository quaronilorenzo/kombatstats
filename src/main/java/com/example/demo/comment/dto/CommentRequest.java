package com.example.demo.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CommentRequest(

        @NotNull(message = "Comment must belong to a post")
        Long postId,

        // If null is the first comment in hierarchical way.
        Long parentCommentId,

        @NotBlank(message = "Comment must have a body")
        String body
) {}
