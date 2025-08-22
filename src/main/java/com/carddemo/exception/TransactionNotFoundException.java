package com.carddemo.exception;

public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(String transactionId) {
        super("Transaction ID NOT found: " + transactionId);
    }
}