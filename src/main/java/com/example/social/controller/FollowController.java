package com.example.social.controller;

import com.example.social.service.FollowService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users/{id}/follow")
public class FollowController {

    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    @PostMapping
    @SecurityRequirement(name = "basicAuth")
    @Parameter(name = "X-Requested-With", in = ParameterIn.HEADER, required = true, example = "REST-Client")
    public ResponseEntity<Void> follow(@PathVariable Long id, Authentication authentication) {
        followService.follow(id, authentication);
        return ResponseEntity.status(201).build();
    }

    @DeleteMapping
    @SecurityRequirement(name = "basicAuth")
    @Parameter(name = "X-Requested-With", in = ParameterIn.HEADER, required = true, example = "REST-Client")
    public ResponseEntity<Void> unfollow(@PathVariable Long id, Authentication authentication) {
        followService.unfollow(id, authentication);
        return ResponseEntity.noContent().build();
    }
}
