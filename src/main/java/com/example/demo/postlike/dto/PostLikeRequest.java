package com.example.demo.postlike.dto;

import jakarta.validation.constraints.NotNull;

public record PostLikeRequest(

        @NotNull(message = "Like must belong to a post")
        Long postId
) {}
