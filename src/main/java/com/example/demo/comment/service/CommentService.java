package com.example.demo.comment.service;

import com.example.demo.comment.dto.CommentRequest;
import com.example.demo.comment.dto.CommentResponse;
import com.example.demo.comment.dto.CommentTreeResponse;
import com.example.demo.comment.dto.mapper.CommentMapper;
import com.example.demo.comment.entity.Comment;
import com.example.demo.comment.exceptions.CommentNotFoundException;
import com.example.demo.comment.exceptions.ParentCommentPostMismatchException;
import com.example.demo.comment.repository.CommentRepository;
import com.example.demo.post.entity.Post;
import com.example.demo.post.service.PostService;
import com.example.demo.user.entity.User;
import com.example.demo.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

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

    public List<CommentTreeResponse> getCommentTreeByPostId(long postId){
        postService.getPostById(postId);
        List<Comment> rawComments = commentRepository.findCommentTreeByPostId(postId);
        for(Comment comment : rawComments){
            System.out.println(comment.getId());
        }

        System.out.println("ciao");
        List<Comment> roots = getRoots(rawComments);
        List<Comment> childrens = getChildrens(rawComments);
        Map<Long, List<Comment>> childrenByParentId = childrens.stream().collect(Collectors.groupingBy(children -> {
             return children.getParent().getId();
        }));
        List<CommentTreeResponse> nodes = new ArrayList<>();
        for(Comment root : roots){
            nodes.add(buildNode(root, childrenByParentId));
        }
        return nodes;
    }

    private CommentTreeResponse buildNode(Comment comment, Map<Long, List<Comment>> childrenByParentId){
        List<CommentTreeResponse> childNodes = new ArrayList<>();
        List<Comment> replies = childrenByParentId.getOrDefault(comment.getId(), List.of());
        for(Comment reply : replies){
            childNodes.add(buildNode(reply, childrenByParentId));
        }
        return commentMapper.commentToCommentTreeResponse(comment, childNodes);
    }

    private List<Comment> getRoots(List<Comment> rawComments){
        return rawComments.stream().filter(comment -> {
            return comment.getParent() == null;
        }).toList();
    }

    private List<Comment> getChildrens(List<Comment> rawComments){
        return rawComments.stream().filter(comment -> {
            return comment.getParent() != null;
        }).toList();
    }



}
