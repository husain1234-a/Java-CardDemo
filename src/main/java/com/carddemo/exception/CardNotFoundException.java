package com.carddemo.exception;

/**
 * Card Not Found Exception - thrown when card is not found
 * Equivalent to VSAM record not found conditions
 */
public class CardNotFoundException extends RuntimeException {

    public CardNotFoundException(String message) {
        super(message);
    }

    public CardNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}