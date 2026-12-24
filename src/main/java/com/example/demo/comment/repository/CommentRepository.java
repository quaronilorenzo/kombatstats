package com.example.demo.comment.repository;

import com.example.demo.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    @Query(value = """
            WITH RECURSIVE hierarchy AS (
                    SELECT comments.id, comments.post_id, comments.author_id, comments.parent_comment_id, comments.body, comments.created_at
                    FROM comments
                    WHERE parent_comment_id IS NULL AND
                    post_id = :postId
                    UNION ALL
                    SELECT comments.id, comments.post_id, comments.author_id, comments.parent_comment_id, comments.body, comments.created_at
                    FROM comments
                    JOIN hierarchy ON comments.parent_comment_id = hierarchy.id
                    WHERE comments.post_id = :postId
            )
            SELECT * FROM Hierarchy
            ORDER BY created_at, id
       \s""", nativeQuery = true)
    List<Comment> findCommentTreeByPostId(long postId);

}
