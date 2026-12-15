package com.example.social.repository;

import java.util.List;

import com.example.social.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("select comment from Comment comment where comment.post.id = :postId order by comment.id")
    List<Comment> findAllByPostId(@Param("postId") Long postId);
}
