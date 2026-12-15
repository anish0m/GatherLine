package com.example.social.service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.example.social.dto.PostResponse;
import com.example.social.entity.Post;
import com.example.social.repository.PopularPostProjection;
import com.example.social.repository.PostRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PopularPostService {

    private static final int POPULAR_POST_LIMIT = 5;

    private final PostRepository postRepository;

    public PopularPostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Transactional(readOnly = true)
    public List<PostResponse> findPopularPosts() {
        List<PopularPostProjection> rankings = postRepository.findPopularPostIds(
                PageRequest.of(0, POPULAR_POST_LIMIT));
        List<Long> postIds = rankings.stream().map(PopularPostProjection::getPostId).toList();
        Map<Long, Post> postsById = postRepository.findAllById(postIds).stream()
                .collect(Collectors.toMap(Post::getId, Function.identity()));
        return postIds.stream()
                .map(postsById::get)
                .map(this::toResponse)
                .toList();
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(post.getId(), post.getAuthor().getId(), post.getText(), post.getCreatedAt());
    }
}
