package com.carddemo.exception;

/**
 * Authentication Exception - thrown when user authentication fails
 * Equivalent to authentication errors in COSGN00C
 */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}