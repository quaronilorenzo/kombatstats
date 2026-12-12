package com.example.demo.comment.exceptions;

public class ParentCommentPostMismatchException extends RuntimeException {
    public ParentCommentPostMismatchException(Long parentCommentId, Long postId) {
        super("Comment " + parentCommentId + " does not belong to post " + postId);
    }
}
