package com.carddemo.exception;

/**
 * Account Not Found Exception - thrown when account is not found
 * Equivalent to VSAM record not found conditions
 */
public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(String message) {
        super(message);
    }

    public AccountNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}