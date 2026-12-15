package com.example.social.service;

import com.example.social.entity.User;
import com.example.social.exception.SelfFollowException;
import com.example.social.exception.UserNotFoundException;
import com.example.social.repository.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class FollowTargetValidator {

    private final UserRepository userRepository;

    public FollowTargetValidator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public User resolveTarget(User follower, Long targetId) {
        if (follower.getId().equals(targetId)) {
            throw new SelfFollowException();
        }

        return userRepository.findById(targetId)
                .orElseThrow(() -> new UserNotFoundException(targetId));
    }
}
