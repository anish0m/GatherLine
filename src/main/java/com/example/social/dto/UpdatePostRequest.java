package com.example.social.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdatePostRequest(@NotBlank String text) {
}
