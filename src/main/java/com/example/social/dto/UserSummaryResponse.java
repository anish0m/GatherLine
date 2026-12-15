package com.example.social.dto;

public record UserSummaryResponse(
        long totalPosts,
        long totalFollowers,
        long totalFollowing,
        long totalLikesReceived) {
}
