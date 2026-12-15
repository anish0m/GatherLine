package com.example.social.exception;

public class SelfFollowException extends IllegalArgumentException {

    public SelfFollowException() {
        super("A user cannot follow themselves");
    }
}
