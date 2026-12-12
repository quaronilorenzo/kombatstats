package com.example.demo.comment.costants;

public interface CommentErrors {
    String commentNotFoundUri = "http://localhost:8080/errors/comment-not-found";
    String commentNotFoundMessage = "Comment not found";

    String parentCommentPostMismatchUri = "http://localhost:8080/errors/parent-comment-post-mismatch";
    String parentCommentPostMismatchMessage = "Parent comment belongs to a different post";
}
