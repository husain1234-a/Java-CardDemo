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
 * Main Menu Controller - Translated from COMEN01C.cbl
 * Handles main menu display and navigation for regular users
 * Equivalent to CM00 transaction in CICS
 */
@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
@Slf4j
public class MainMenuController {

    private final MenuService menuService;
    private final UserService userService;
    private final AuthenticationService authenticationService;

    /**
     * Display main menu - equivalent to SEND-MENU-SCREEN
     * 
     * @param userId User ID from session/token
     * @return Main menu with options
     */
    @GetMapping("/main/{userId}")
    public ResponseEntity<MenuResponse> getMainMenu(@PathVariable String userId) {
        log.info("Displaying main menu for user: {}", userId);

        try {
            // Get user details - equivalent to COMMAREA processing
            User user = userService.findByUserId(userId);
            
            // Verify user is not admin (should use admin menu instead)
            if (authenticationService.isAdminUser(user)) {
                log.warn("Admin user {} accessing main menu, redirecting to admin menu", userId);
                return ResponseEntity.badRequest().build();
            }

            // Build menu response - equivalent to BUILD-MENU-OPTIONS
            MenuResponse menuResponse = menuService.getMainMenu(user);
            
            return ResponseEntity.ok(menuResponse);

        } catch (Exception ex) {
            log.error("Error displaying main menu for user {}: {}", userId, ex.getMessage());
            throw ex;
        }
    }

    /**
     * Process menu option selection - equivalent to PROCESS-ENTER-KEY
     * 
     * @param userId User ID
     * @param menuRequest Menu option selection
     * @return Navigation response with next endpoint
     */
    @PostMapping("/main/{userId}/select")
    public ResponseEntity<Map<String, Object>> selectMenuOption(@PathVariable String userId,
                                                               @Valid @RequestBody MenuRequest menuRequest) {
        log.info("Processing menu option {} for user: {}", menuRequest.getOption(), userId);

        try {
            // Get user details
            User user = userService.findByUserId(userId);
            
            // Verify user access - equivalent to user type validation
            if (authenticationService.isAdminUser(user)) {
                throw new IllegalArgumentException("Admin users should use admin menu");
            }

            // Process menu selection - equivalent to XCTL logic
            String nextEndpoint = menuService.processMenuOption(menuRequest.getOption(), user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("nextEndpoint", nextEndpoint);
            response.put("option", menuRequest.getOption());
            response.put("message", "Option selected successfully");
            response.put("userId", userId);

            log.info("User {} selected option {}, redirecting to: {}", 
                    userId, menuRequest.getOption(), nextEndpoint);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException ex) {
            log.warn("Invalid menu option {} for user {}: {}", 
                    menuRequest.getOption(), userId, ex.getMessage());
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", ex.getMessage());
            errorResponse.put("option", menuRequest.getOption());
            
            return ResponseEntity.badRequest().body(errorResponse);

        } catch (Exception ex) {
            log.error("Error processing menu option {} for user {}: {}", 
                    menuRequest.getOption(), userId, ex.getMessage());
            throw ex;
        }
    }

    /**
     * Return to signon - equivalent to PF3 key processing
     * 
     * @param userId User ID
     * @return Logout confirmation
     */
    @PostMapping("/main/{userId}/exit")
    public ResponseEntity<Map<String, String>> exitToSignon(@PathVariable String userId) {
        log.info("User {} exiting to signon screen", userId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Returning to signon screen");
        response.put("nextEndpoint", "/api/auth/login");
        
        return ResponseEntity.ok(response);
    }
}