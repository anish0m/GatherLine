package com.example.social.service;

import java.util.List;

import com.example.social.dto.CommentResponse;
import com.example.social.dto.CreateCommentRequest;
import com.example.social.dto.UpdateCommentRequest;
import com.example.social.entity.Comment;
import com.example.social.entity.Post;
import com.example.social.entity.User;
import com.example.social.exception.CommentNotFoundException;
import com.example.social.exception.ForbiddenOperationException;
import com.example.social.exception.PostNotFoundException;
import com.example.social.exception.UserNotFoundException;
import com.example.social.repository.CommentRepository;
import com.example.social.repository.PostRepository;
import com.example.social.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public CommentService(CommentRepository commentRepository, PostRepository postRepository,
            UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CommentResponse create(Long postId, CreateCommentRequest request, Authentication authentication) {
        Post post = post(postId);
        User author = currentUser(authentication);
        return toResponse(commentRepository.save(new Comment(post, author, request.text())));
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> list(Long postId) {
        post(postId);
        return commentRepository.findAllByPostId(postId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public CommentResponse update(Long id, UpdateCommentRequest request, Authentication authentication) {
        Comment comment = ownedComment(id, authentication);
        comment.changeText(request.text());
        return toResponse(comment);
    }

    @Transactional
    public void delete(Long id, Authentication authentication) {
        commentRepository.delete(ownedComment(id, authentication));
    }

    private Comment ownedComment(Long id, Authentication authentication) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException(id));
        User actor = currentUser(authentication);
        if (!comment.getAuthor().getId().equals(actor.getId())) {
            throw new ForbiddenOperationException("Only the comment owner can modify this comment");
        }
        return comment;
    }

    private Post post(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId));
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException(authentication.getName()));
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(comment.getId(), comment.getPost().getId(), comment.getAuthor().getId(),
                comment.getText());
    }
}
