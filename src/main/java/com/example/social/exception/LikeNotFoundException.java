package com.example.social.exception;

public class LikeNotFoundException extends RuntimeException {

    public LikeNotFoundException() {
        super("Like relationship not found");
    }
}
