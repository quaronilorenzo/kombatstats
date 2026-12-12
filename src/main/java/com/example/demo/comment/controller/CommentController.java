package com.example.demo.comment.controller;

import com.example.demo.comment.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RequestMapping("comments")
@RestController
public class CommentController {
    @Autowired
    CommentService commentService;

    ResponseEntity<> addComment



}
