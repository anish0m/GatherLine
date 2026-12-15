package com.example.social.repository;

import com.example.social.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {

    long countByAuthorId(Long authorId);

    @Query("""
            select post from Post post
            where exists (
                select follow from Follow follow
                where follow.id.followerId = :actorId
                  and follow.id.followedId = post.author.id
            )
            order by post.createdAt desc, post.id desc
            """)
    Page<Post> findFeedByActorId(@Param("actorId") Long actorId, Pageable pageable);
}
