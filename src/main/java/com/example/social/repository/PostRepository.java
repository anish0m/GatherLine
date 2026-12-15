package com.example.social.repository;

import com.example.social.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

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

    @Query("""
            select post.id as postId, count(postLike.id) as likeCount
            from Post post
            left join PostLike postLike on postLike.post.id = post.id
            group by post.id
            order by count(postLike.id) desc, post.id desc
            """)
    List<PopularPostProjection> findPopularPostIds(Pageable pageable);
}
