package com.example.social.repository;

import com.example.social.entity.PostLike;
import com.example.social.entity.PostLikeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostLikeRepository extends JpaRepository<PostLike, PostLikeId> {

    boolean existsByIdUserIdAndIdPostId(Long userId, Long postId);

    @Query("select count(postLike) from PostLike postLike where postLike.id.postId = :postId")
    long countLikesByPostId(@Param("postId") Long postId);

    @Query("select count(postLike) from PostLike postLike where postLike.post.author.id = :authorId")
    long countLikesReceivedByAuthorId(@Param("authorId") Long authorId);
}
