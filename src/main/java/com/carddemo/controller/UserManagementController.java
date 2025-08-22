package com.carddemo.controller;

import com.carddemo.dto.UserDto;
import com.carddemo.dto.UserListResponse;
import com.carddemo.dto.UserCreateRequest;
import com.carddemo.dto.UserUpdateRequest;
import com.carddemo.service.UserManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * User Management Controller - REST API endpoints for user administration
 * Translates CICS transactions CU00, CU01, CU02, CU03 to REST APIs
 */
@RestController
@RequestMapping("/api/admin/users")
public class UserManagementController {

    @Autowired
    private UserManagementService userManagementService;

    /**
     * Get user list with pagination - CU00 (COUSR00C)
     * @param startId Starting user ID for pagination
     * @param page Page number (default 0)
     * @return Paginated user list
     */
    @GetMapping
    public ResponseEntity<UserListResponse> getUserList(
            @RequestParam(required = false) String startId,
            @RequestParam(defaultValue = "0") int page) {
        
        UserListResponse response = userManagementService.getUserList(startId, page);
        return ResponseEntity.ok(response);
    }

    /**
     * Get user by ID - Used by update and delete operations
     * @param userId User ID to retrieve
     * @return User details
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserDto> getUserById(@PathVariable String userId) {
        UserDto user = userManagementService.getUserById(userId);
        return ResponseEntity.ok(user);
    }

    /**
     * Create new user - CU01 (COUSR01C)
     * @param request User creation request
     * @return Success message
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> createUser(@RequestBody UserCreateRequest request) {
        String message = userManagementService.createUser(request);
        
        Map<String, String> response = Map.of("message", message);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Update user - CU02 (COUSR02C)
     * @param userId User ID to update
     * @param request User update request
     * @return Success message
     */
    @PutMapping("/{userId}")
    public ResponseEntity<Map<String, String>> updateUser(
            @PathVariable String userId,
            @RequestBody UserUpdateRequest request) {
        
        String message = userManagementService.updateUser(userId, request);
        
        Map<String, String> response = Map.of("message", message);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete user - CU03 (COUSR03C)
     * @param userId User ID to delete
     * @return Success message
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable String userId) {
        String message = userManagementService.deleteUser(userId);
        
        Map<String, String> response = Map.of("message", message);
        return ResponseEntity.ok(response);
    }

    /**
     * Navigate to previous page - PF7 equivalent
     * @param firstId First user ID from current page
     * @param page Current page number
     * @return Previous page of users
     */
    @GetMapping("/previous")
    public ResponseEntity<UserListResponse> getPreviousPage(
            @RequestParam String firstId,
            @RequestParam int page) {
        
        if (page <= 1) {
            return ResponseEntity.badRequest().build();
        }
        
        UserListResponse response = userManagementService.getUserList(firstId, page - 2);
        return ResponseEntity.ok(response);
    }

    /**
     * Navigate to next page - PF8 equivalent
     * @param lastId Last user ID from current page
     * @param page Current page number
     * @return Next page of users
     */
    @GetMapping("/next")
    public ResponseEntity<UserListResponse> getNextPage(
            @RequestParam String lastId,
            @RequestParam int page) {
        
        UserListResponse response = userManagementService.getUserList(lastId, page);
        return ResponseEntity.ok(response);
    }
}