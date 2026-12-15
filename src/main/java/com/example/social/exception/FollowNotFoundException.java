package com.example.social.exception;

public class FollowNotFoundException extends RuntimeException {

    public FollowNotFoundException() {
        super("Follow relationship not found");
    }
}
