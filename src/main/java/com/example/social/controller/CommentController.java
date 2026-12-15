package com.example.social.controller;

import java.util.List;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import com.example.social.dto.CommentResponse;
import com.example.social.dto.CreateCommentRequest;
import com.example.social.dto.UpdateCommentRequest;
import com.example.social.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/posts/{postId}/comments")
    @SecurityRequirement(name = "basicAuth")
    @Parameter(name = "X-Requested-With", in = ParameterIn.HEADER, required = true, example = "REST-Client")
    public ResponseEntity<CommentResponse> create(@PathVariable Long postId,
            @Valid @RequestBody CreateCommentRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.create(postId, request, authentication));
    }

    @GetMapping("/posts/{postId}/comments")
    public List<CommentResponse> list(@PathVariable Long postId) {
        return commentService.list(postId);
    }

    @PatchMapping("/comments/{id}")
    @SecurityRequirement(name = "basicAuth")
    @Parameter(name = "X-Requested-With", in = ParameterIn.HEADER, required = true, example = "REST-Client")
    public CommentResponse update(@PathVariable Long id, @Valid @RequestBody UpdateCommentRequest request,
            Authentication authentication) {
        return commentService.update(id, request, authentication);
    }

    @DeleteMapping("/comments/{id}")
    @SecurityRequirement(name = "basicAuth")
    @Parameter(name = "X-Requested-With", in = ParameterIn.HEADER, required = true, example = "REST-Client")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        commentService.delete(id, authentication);
        return ResponseEntity.noContent().build();
    }
}
