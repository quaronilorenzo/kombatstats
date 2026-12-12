package com.example.demo.comment.exceptions;

public class CommentNotFoundException extends RuntimeException {
    public CommentNotFoundException(Long commentId) {
        super("Comment " + commentId + " does not exist");
    }
}
