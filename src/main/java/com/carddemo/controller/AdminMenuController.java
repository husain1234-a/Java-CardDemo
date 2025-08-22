package com.carddemo.controller;

import com.carddemo.dto.MenuRequest;
import com.carddemo.dto.MenuResponse;
import com.carddemo.model.User;
import com.carddemo.service.AuthenticationService;
import com.carddemo.service.MenuService;
import com.carddemo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Admin Menu Controller - Translated from COADM01C.cbl
 * Handles admin menu display and navigation for admin users
 * Equivalent to CA00 transaction in CICS
 */
@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
@Slf4j
public class AdminMenuController {

    private final MenuService menuService;
    private final UserService userService;
    private final AuthenticationService authenticationService;

    /**
     * Display admin menu - equivalent to SEND-MENU-SCREEN
     * 
     * @param userId Admin user ID from session/token
     * @return Admin menu with options
     */
    @GetMapping("/admin/{userId}")
    public ResponseEntity<MenuResponse> getAdminMenu(@PathVariable String userId) {
        log.info("Displaying admin menu for user: {}", userId);

        try {
            // Get user details - equivalent to COMMAREA processing
            User user = userService.findByUserId(userId);
            
            // Verify user is admin - equivalent to user type validation
            if (!authenticationService.isAdminUser(user)) {
                log.warn("Non-admin user {} attempting to access admin menu", userId);
                throw new IllegalArgumentException("Access denied - Admin privileges required");
            }

            // Build admin menu response - equivalent to BUILD-MENU-OPTIONS
            MenuResponse menuResponse = menuService.getAdminMenu(user);
            
            return ResponseEntity.ok(menuResponse);

        } catch (Exception ex) {
            log.error("Error displaying admin menu for user {}: {}", userId, ex.getMessage());
            throw ex;
        }
    }

    /**
     * Process admin menu option selection - equivalent to PROCESS-ENTER-KEY
     * 
     * @param userId Admin user ID
     * @param menuRequest Menu option selection
     * @return Navigation response with next endpoint
     */
    @PostMapping("/admin/{userId}/select")
    public ResponseEntity<Map<String, Object>> selectAdminMenuOption(@PathVariable String userId,
                                                                    @Valid @RequestBody MenuRequest menuRequest) {
        log.info("Processing admin menu option {} for user: {}", menuRequest.getOption(), userId);

        try {
            // Get user details
            User user = userService.findByUserId(userId);
            
            // Verify admin access - equivalent to user type validation
            if (!authenticationService.isAdminUser(user)) {
                throw new IllegalArgumentException("Access denied - Admin privileges required");
            }

            // Process admin menu selection - equivalent to XCTL logic
            String nextEndpoint = menuService.processMenuOption(menuRequest.getOption(), user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("nextEndpoint", nextEndpoint);
            response.put("option", menuRequest.getOption());
            response.put("message", "Admin option selected successfully");
            response.put("userId", userId);

            log.info("Admin user {} selected option {}, redirecting to: {}", 
                    userId, menuRequest.getOption(), nextEndpoint);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException ex) {
            log.warn("Invalid admin menu option {} for user {}: {}", 
                    menuRequest.getOption(), userId, ex.getMessage());
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", ex.getMessage());
            errorResponse.put("option", menuRequest.getOption());
            
            return ResponseEntity.badRequest().body(errorResponse);

        } catch (Exception ex) {
            log.error("Error processing admin menu option {} for user {}: {}", 
                    menuRequest.getOption(), userId, ex.getMessage());
            throw ex;
        }
    }

    /**
     * Return to signon - equivalent to PF3 key processing
     * 
     * @param userId Admin user ID
     * @return Logout confirmation
     */
    @PostMapping("/admin/{userId}/exit")
    public ResponseEntity<Map<String, String>> exitToSignon(@PathVariable String userId) {
        log.info("Admin user {} exiting to signon screen", userId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Returning to signon screen");
        response.put("nextEndpoint", "/api/auth/login");
        
        return ResponseEntity.ok(response);
    }
}