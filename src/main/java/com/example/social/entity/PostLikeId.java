package com.example.social.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Embeddable;

@Embeddable
public class PostLikeId implements Serializable {

    private Long userId;
    private Long postId;

    protected PostLikeId() {
    }

    public PostLikeId(Long userId, Long postId) {
        this.userId = userId;
        this.postId = postId;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getPostId() {
        return postId;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof PostLikeId other)) {
            return false;
        }
        return Objects.equals(userId, other.userId) && Objects.equals(postId, other.postId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, postId);
    }
}
