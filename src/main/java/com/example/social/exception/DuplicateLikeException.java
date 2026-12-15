package com.example.social.exception;

public class DuplicateLikeException extends RuntimeException {

    public DuplicateLikeException() {
        super("User has already liked this post");
    }
}
