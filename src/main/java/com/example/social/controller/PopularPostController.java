package com.example.social.controller;

import java.util.List;

import com.example.social.dto.PostResponse;
import com.example.social.service.PopularPostService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/posts")
public class PopularPostController {

    private final PopularPostService popularPostService;

    public PopularPostController(PopularPostService popularPostService) {
        this.popularPostService = popularPostService;
    }

    @GetMapping("/popular")
    public List<PostResponse> findPopularPosts() {
        return popularPostService.findPopularPosts();
    }
}
