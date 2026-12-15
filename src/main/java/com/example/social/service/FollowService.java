package com.example.social.service;

import com.example.social.entity.Follow;
import com.example.social.entity.FollowId;
import com.example.social.entity.User;
import com.example.social.exception.DuplicateFollowException;
import com.example.social.exception.FollowNotFoundException;
import com.example.social.exception.UserNotFoundException;
import com.example.social.repository.FollowRepository;
import com.example.social.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final FollowTargetValidator targetValidator;

    public FollowService(FollowRepository followRepository, UserRepository userRepository,
            FollowTargetValidator targetValidator) {
        this.followRepository = followRepository;
        this.userRepository = userRepository;
        this.targetValidator = targetValidator;
    }

    @Transactional
    public void follow(Long targetId, Authentication authentication) {
        User follower = currentUser(authentication);
        User followed = targetValidator.resolveTarget(follower, targetId);
        FollowId followId = new FollowId(follower.getId(), followed.getId());

        if (followRepository.existsById(followId)) {
            throw new DuplicateFollowException();
        }

        followRepository.save(new Follow(follower, followed));
    }

    @Transactional
    public void unfollow(Long targetId, Authentication authentication) {
        User follower = currentUser(authentication);
        User followed = targetValidator.resolveTarget(follower, targetId);
        FollowId followId = new FollowId(follower.getId(), followed.getId());

        if (!followRepository.existsById(followId)) {
            throw new FollowNotFoundException();
        }

        followRepository.deleteById(followId);
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException(authentication.getName()));
    }
}
