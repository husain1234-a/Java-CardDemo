package com.carddemo.service;

import com.carddemo.model.User;
import com.carddemo.repository.UserRepository;
import com.carddemo.exception.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Authentication Service - Translated from COSGN00C.cbl
 * Handles user authentication and signon logic
 */
@Service
@Transactional(readOnly = true)
public class AuthenticationService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Authenticate user - Equivalent to READ-USER-SEC-FILE paragraph in COSGN00C
     * Returns user type: 'A' for admin, 'U' for user
     */
    public String authenticate(String userId, String password) {
        // Input validation - equivalent to PROCESS-ENTER-KEY validation
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("Please enter User ID ...");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Please enter Password ...");
        }

        // Convert to uppercase - equivalent to FUNCTION UPPER-CASE
        String upperUserId = userId.toUpperCase().trim();
        String upperPassword = password.toUpperCase().trim();

        // Read user security file - equivalent to EXEC CICS READ DATASET(WS-USRSEC-FILE)
        Optional<User> userOptional = userRepository.findByUserId(upperUserId);

        if (userOptional.isEmpty()) {
            // Equivalent to WHEN 13 (record not found)
            throw new ValidationException("User not found. Try again ...");
        }

        User user = userOptional.get();

        // Password validation - equivalent to IF SEC-USR-PWD = WS-USER-PWD
        if (!user.getPassword().equals(upperPassword)) {
            throw new ValidationException("Wrong Password. Try again ...");
        }

        // Return user type for routing decision
        return user.getUserType();
    }

    public User authenticateUser(String userId, String password) {
        String userType = authenticate(userId, password);
        return userRepository.findByUserId(userId.toUpperCase().trim()).orElse(null);
    }

    public boolean isAdminUser(User user) {
        return user != null && "A".equals(user.getUserType());
    }

    public String getNextTransaction(User user) {
        return isAdminUser(user) ? "ADMIN_MENU" : "MAIN_MENU";
    }

}