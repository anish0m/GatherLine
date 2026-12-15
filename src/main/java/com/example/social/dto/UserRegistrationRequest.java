package com.example.social.dto;

import jakarta.validation.constraints.NotBlank;

public record UserRegistrationRequest(
        @NotBlank String name,
        @NotBlank String email,
        @NotBlank String username,
        @NotBlank String password) {
}
