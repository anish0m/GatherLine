package com.example.social.service;

import com.example.social.dto.LikeCountResponse;
import com.example.social.entity.Post;
import com.example.social.entity.PostLike;
import com.example.social.entity.PostLikeId;
import com.example.social.entity.User;
import com.example.social.exception.DuplicateLikeException;
import com.example.social.exception.LikeNotFoundException;
import com.example.social.exception.PostNotFoundException;
import com.example.social.exception.UserNotFoundException;
import com.example.social.repository.PostLikeRepository;
import com.example.social.repository.PostRepository;
import com.example.social.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostLikeService(PostLikeRepository postLikeRepository, PostRepository postRepository,
            UserRepository userRepository) {
        this.postLikeRepository = postLikeRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void like(Long postId, Authentication authentication) {
        User user = currentUser(authentication);
        Post post = post(postId);
        PostLikeId likeId = new PostLikeId(user.getId(), post.getId());

        if (postLikeRepository.existsById(likeId)) {
            throw new DuplicateLikeException();
        }

        postLikeRepository.save(new PostLike(user, post));
    }

    @Transactional
    public void unlike(Long postId, Authentication authentication) {
        User user = currentUser(authentication);
        Post post = post(postId);
        PostLikeId likeId = new PostLikeId(user.getId(), post.getId());

        if (!postLikeRepository.existsById(likeId)) {
            throw new LikeNotFoundException();
        }

        postLikeRepository.deleteById(likeId);
    }

    @Transactional(readOnly = true)
    public LikeCountResponse count(Long postId) {
        post(postId);
        return new LikeCountResponse(postLikeRepository.countLikesByPostId(postId));
    }

    private Post post(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId));
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException(authentication.getName()));
    }
}
