package com.carddemo.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String userId) {
        super("User ID NOT found: " + userId);
    }
}