package com.example.social.exception;

public class DuplicateFollowException extends RuntimeException {

    public DuplicateFollowException() {
        super("Follow relationship already exists");
    }
}
