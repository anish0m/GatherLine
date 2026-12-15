package com.example.social.dto;

public record CommentResponse(Long id, Long postId, Long authorId, String text) {
}
