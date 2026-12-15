package com.example.social.controller;

import com.example.social.dto.UserSummaryResponse;
import com.example.social.service.UserSummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserSummaryController {

    private final UserSummaryService userSummaryService;

    public UserSummaryController(UserSummaryService userSummaryService) {
        this.userSummaryService = userSummaryService;
    }

    @GetMapping("/{id}/summary")
    public UserSummaryResponse getSummary(@PathVariable Long id) {
        return userSummaryService.findByUserId(id);
    }
}
