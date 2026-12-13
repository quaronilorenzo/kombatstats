package com.example.demo.comment.dto.mapper;

import com.example.demo.comment.dto.CommentRequest;
import com.example.demo.comment.dto.CommentResponse;
import com.example.demo.comment.dto.CommentTreeResponse;
import com.example.demo.comment.entity.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "post", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Comment commentRequestToComment(CommentRequest commentRequest);

    @Mapping(source = "post.id", target = "postId")
    @Mapping(source = "author.id", target = "authorId")
    @Mapping(source = "parent.id", target = "parentCommentId")
    CommentResponse commentToCommentResponse(Comment comment);

    List<CommentResponse> commentsToCommentResponses(List<Comment> comments);

    @Mapping(source = "comment.id", target = "id")
    @Mapping(source = "comment.author.id", target = "authorId")
    @Mapping(source = "comment.body", target = "body")
    @Mapping(source = "comment.createdAt", target = "createdAt")
    @Mapping(source = "replies", target = "replies")
    CommentTreeResponse commentToCommentTreeResponse(Comment comment, List<CommentTreeResponse> replies);
}
