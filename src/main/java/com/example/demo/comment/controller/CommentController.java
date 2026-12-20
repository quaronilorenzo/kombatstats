package com.example.demo.comment.controller;

import com.example.demo.comment.dto.CommentRequest;
import com.example.demo.comment.dto.CommentResponse;
import com.example.demo.comment.dto.CommentTreeResponse;
import com.example.demo.comment.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping("comments")
@RestController
public class CommentController {
    @Autowired
    CommentService commentService;

    @PostMapping("/addcomment")
    ResponseEntity<CommentResponse> addComment(@RequestBody @Valid CommentRequest commentRequest, @AuthenticationPrincipal(errorOnInvalidType = true) Long authorId){
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addComment(commentRequest, authorId));
    }

    @GetMapping("/commentsbypost")
    ResponseEntity<List<CommentTreeResponse>> getCommentTreeByPostId(@RequestParam Long postId){
        return ResponseEntity.ok(commentService.getCommentTreeByPostId(postId));
    }
}
