package com.example.social.controller;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;

import com.example.social.dto.PublicUserResponse;
import com.example.social.dto.UserRegistrationRequest;
import com.example.social.dto.UserRegistrationResponse;
import com.example.social.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @Parameter(name = "X-Requested-With", in = ParameterIn.HEADER, required = true, example = "REST-Client")
    public ResponseEntity<UserRegistrationResponse> register(@Valid @RequestBody UserRegistrationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @GetMapping("/{id}")
    public PublicUserResponse getById(@PathVariable Long id) {
        return userService.findPublicUserById(id);
    }

    @GetMapping("/me")
    public PublicUserResponse getCurrentUser(Authentication authentication) {
        return userService.findCurrentUser(authentication.getName());
    }
}
