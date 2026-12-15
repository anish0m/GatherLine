package com.example.social.service;

import com.example.social.dto.UserSummaryResponse;
import com.example.social.exception.UserNotFoundException;
import com.example.social.repository.FollowRepository;
import com.example.social.repository.PostLikeRepository;
import com.example.social.repository.PostRepository;
import com.example.social.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserSummaryService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final FollowRepository followRepository;
    private final PostLikeRepository postLikeRepository;

    public UserSummaryService(UserRepository userRepository, PostRepository postRepository,
            FollowRepository followRepository, PostLikeRepository postLikeRepository) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.followRepository = followRepository;
        this.postLikeRepository = postLikeRepository;
    }

    @Transactional(readOnly = true)
    public UserSummaryResponse findByUserId(Long userId) {
        userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        return new UserSummaryResponse(
                postRepository.countByAuthorId(userId),
                followRepository.countByIdFollowedId(userId),
                followRepository.countByIdFollowerId(userId),
                postLikeRepository.countLikesReceivedByAuthorId(userId));
    }
}
