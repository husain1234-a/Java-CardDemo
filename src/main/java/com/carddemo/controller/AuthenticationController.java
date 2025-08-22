package com.carddemo.controller;

import com.carddemo.dto.LoginRequest;
import com.carddemo.dto.LoginResponse;
import com.carddemo.model.User;
import com.carddemo.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller - Translated from COSGN00C.cbl
 * Handles user authentication and signon functionality
 * Equivalent to CC00 transaction in CICS
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    /**
     * User signon endpoint - equivalent to COSGN00C main processing
     * Handles DFHENTER key processing from BMS map
     * 
     * @param loginRequest Login credentials
     * @return Login response with user info and next transaction
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Login attempt for user: {}", loginRequest.getUserId());

        try {
            // Authenticate user - equivalent to READ-USER-SEC-FILE
            User authenticatedUser = authenticationService.authenticateUser(
                loginRequest.getUserId(), 
                loginRequest.getPassword()
            );

            // Determine next transaction - equivalent to XCTL logic
            String nextTransaction = authenticationService.getNextTransaction(authenticatedUser);
            boolean isAdmin = authenticationService.isAdminUser(authenticatedUser);
            
            // Build appropriate menu endpoint
            String menuEndpoint = isAdmin ? 
                "/api/menu/admin/" + authenticatedUser.getUserId() : 
                "/api/menu/main/" + authenticatedUser.getUserId();

            // Create response - equivalent to successful authentication flow
            LoginResponse response = new LoginResponse(
                authenticatedUser.getUserId(),
                authenticatedUser.getFirstName(),
                authenticatedUser.getLastName(),
                authenticatedUser.getUserType(),
                menuEndpoint,
                isAdmin
            );

            log.info("User {} authenticated successfully, next transaction: {}", 
                    authenticatedUser.getUserId(), nextTransaction);

            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("Authentication failed for user {}: {}", loginRequest.getUserId(), ex.getMessage());
            throw ex; // Let GlobalExceptionHandler handle it
        }
    }

    /**
     * Logout endpoint - equivalent to PF3 key processing
     * 
     * @return Logout confirmation message
     */
    @PostMapping("/logout")
    public ResponseEntity<LoginResponse> logout() {
        log.info("User logout requested");
        
        LoginResponse response = new LoginResponse();
        response.setMessage("Thank you for using CardDemo. Goodbye!");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint
     * 
     * @return System status
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("CardDemo Authentication Service is running");
    }
}