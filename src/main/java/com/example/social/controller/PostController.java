package com.example.social.controller;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import com.example.social.dto.CreatePostRequest;
import com.example.social.dto.PostResponse;
import com.example.social.dto.UpdatePostRequest;
import com.example.social.service.PostService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/posts")
@SecurityRequirement(name = "basicAuth")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    @Parameter(name = "X-Requested-With", in = ParameterIn.HEADER, required = true, example = "REST-Client")
    public ResponseEntity<PostResponse> create(@Valid @RequestBody CreatePostRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.create(request, authentication));
    }

    @PatchMapping("/{id}")
    @Parameter(name = "X-Requested-With", in = ParameterIn.HEADER, required = true, example = "REST-Client")
    public PostResponse update(@PathVariable Long id, @Valid @RequestBody UpdatePostRequest request,
            Authentication authentication) {
        return postService.update(id, request, authentication);
    }

    @DeleteMapping("/{id}")
    @Parameter(name = "X-Requested-With", in = ParameterIn.HEADER, required = true, example = "REST-Client")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        postService.delete(id, authentication);
        return ResponseEntity.noContent().build();
    }
}
