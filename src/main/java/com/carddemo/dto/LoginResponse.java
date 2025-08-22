package com.carddemo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Login Response DTO - equivalent to successful signon response
 * Contains user information and next transaction
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String userId;
    private String firstName;
    private String lastName;
    private String userType;
    private String nextTransaction;
    private boolean isAdmin;
    private String message;

    public LoginResponse(String userId, String firstName, String lastName, String userType, String nextTransaction, boolean isAdmin) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.userType = userType;
        this.nextTransaction = nextTransaction;
        this.isAdmin = isAdmin;
        this.message = "Login successful";
    }
}