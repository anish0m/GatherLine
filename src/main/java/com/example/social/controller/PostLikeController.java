package com.example.social.controller;

import com.example.social.dto.LikeCountResponse;
import com.example.social.service.PostLikeService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/posts/{id}/likes")
public class PostLikeController {

    private final PostLikeService postLikeService;

    public PostLikeController(PostLikeService postLikeService) {
        this.postLikeService = postLikeService;
    }

    @PostMapping
    @SecurityRequirement(name = "basicAuth")
    @Parameter(name = "X-Requested-With", in = ParameterIn.HEADER, required = true, example = "REST-Client")
    public ResponseEntity<Void> like(@PathVariable Long id, Authentication authentication) {
        postLikeService.like(id, authentication);
        return ResponseEntity.status(201).build();
    }

    @DeleteMapping
    @SecurityRequirement(name = "basicAuth")
    @Parameter(name = "X-Requested-With", in = ParameterIn.HEADER, required = true, example = "REST-Client")
    public ResponseEntity<Void> unlike(@PathVariable Long id, Authentication authentication) {
        postLikeService.unlike(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public LikeCountResponse count(@PathVariable Long id) {
        return postLikeService.count(id);
    }
}
