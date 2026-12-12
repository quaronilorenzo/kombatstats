package com.example.demo.comment.service;

import com.example.demo.comment.dto.CommentRequest;
import com.example.demo.comment.dto.CommentResponse;
import com.example.demo.comment.dto.mapper.CommentMapper;
import com.example.demo.comment.entity.Comment;
import com.example.demo.comment.exceptions.CommentNotFoundException;
import com.example.demo.comment.exceptions.ParentCommentPostMismatchException;
import com.example.demo.comment.repository.CommentRepository;
import com.example.demo.post.dto.PostRequest;
import com.example.demo.post.entity.Post;
import com.example.demo.post.service.PostService;
import com.example.demo.user.entity.User;
import com.example.demo.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class CommentService {
    CommentRepository commentRepository;

    PostService postService;

    CommentMapper commentMapper;

    UserService userService;

    public CommentService(CommentRepository commentRepository, PostService postService, CommentMapper commentMapper, UserService userService) {
        this.commentRepository = commentRepository;
        this.postService = postService;
        this.commentMapper = commentMapper;
        this.userService = userService;
    }

    @Transactional
    public CommentResponse addComment(CommentRequest commentRequest, Long authorId){
        Post post = postService.getPostById(commentRequest.postId());
        Comment comment = commentMapper.commentRequestToComment(commentRequest);

        comment.setPost(post);

        if(commentRequest.parentCommentId() != null){
            Comment parentComment = commentRepository.findById(commentRequest.parentCommentId())
                    .orElseThrow(() -> new CommentNotFoundException(commentRequest.parentCommentId()));
            if(!Objects.equals(parentComment.getPost().getId(), post.getId())){
                throw new ParentCommentPostMismatchException(parentComment.getId(), post.getId());
            }
            comment.setParent(parentComment);
        }

        User author = userService.getUserById(authorId);
        comment.setAuthor(author);

        return commentMapper.commentToCommentResponse(commentRepository.save(comment));
    }


}
