package com.example.social.service;

import com.example.social.dto.PageResponse;
import com.example.social.dto.PostResponse;
import com.example.social.entity.Post;
import com.example.social.entity.User;
import com.example.social.exception.UserNotFoundException;
import com.example.social.repository.PostRepository;
import com.example.social.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedService {

    private static final int MAX_PAGE_SIZE = 100;

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public FeedService(PostRepository postRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<PostResponse> findFeed(int page, int size, Authentication authentication) {
        validatePageParameters(page, size);
        User actor = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException(authentication.getName()));
        Page<Post> posts = postRepository.findFeedByActorId(actor.getId(), PageRequest.of(page, size));
        return new PageResponse<>(posts.getContent().stream().map(this::toResponse).toList(),
                posts.getNumber(), posts.getSize(), posts.getTotalElements(), posts.getTotalPages());
    }

    private void validatePageParameters(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("page must be greater than or equal to 0");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(post.getId(), post.getAuthor().getId(), post.getText(), post.getCreatedAt());
    }
}
