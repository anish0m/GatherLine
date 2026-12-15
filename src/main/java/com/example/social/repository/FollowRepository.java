package com.example.social.repository;

import com.example.social.entity.Follow;
import com.example.social.entity.FollowId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FollowRepository extends JpaRepository<Follow, FollowId> {

    boolean existsByIdFollowerIdAndIdFollowedId(Long followerId, Long followedId);

    long countByIdFollowedId(Long followedId);

    long countByIdFollowerId(Long followerId);
}
