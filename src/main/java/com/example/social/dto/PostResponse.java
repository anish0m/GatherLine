package com.example.social.dto;

import java.time.Instant;

public record PostResponse(Long id, Long authorId, String text, Instant createdAt) {
}
