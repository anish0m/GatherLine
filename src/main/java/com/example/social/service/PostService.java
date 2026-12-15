package com.example.social.service;

import java.time.Instant;

import com.example.social.dto.CreatePostRequest;
import com.example.social.dto.PostResponse;
import com.example.social.dto.UpdatePostRequest;
import com.example.social.entity.Post;
import com.example.social.entity.User;
import com.example.social.exception.ForbiddenOperationException;
import com.example.social.exception.PostNotFoundException;
import com.example.social.exception.UserNotFoundException;
import com.example.social.repository.PostRepository;
import com.example.social.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostService(PostRepository postRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PostResponse create(CreatePostRequest request, Authentication authentication) {
        User author = currentUser(authentication);
        Post savedPost = postRepository.save(new Post(author, request.text(), Instant.now()));
        return toResponse(savedPost);
    }

    @Transactional
    public PostResponse update(Long id, UpdatePostRequest request, Authentication authentication) {
        Post post = ownedPost(id, authentication);
        post.changeText(request.text());
        return toResponse(post);
    }

    @Transactional
    public void delete(Long id, Authentication authentication) {
        postRepository.delete(ownedPost(id, authentication));
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException(authentication.getName()));
    }

    private Post ownedPost(Long id, Authentication authentication) {
        Post post = postRepository.findById(id).orElseThrow(() -> new PostNotFoundException(id));
        User actor = currentUser(authentication);
        if (!post.getAuthor().getId().equals(actor.getId())) {
            throw new ForbiddenOperationException("Only the post owner can modify this post");
        }
        return post;
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(post.getId(), post.getAuthor().getId(), post.getText(), post.getCreatedAt());
    }
}
