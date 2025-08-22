package com.carddemo.service;

import com.carddemo.model.User;
import com.carddemo.repository.UserRepository;
import com.carddemo.exception.AuthenticationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * User Service - Business logic for user operations
 * Supports menu controllers and user management
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;

    /**
     * Find user by user ID
     * 
     * @param userId User ID to search
     * @return User if found
     * @throws AuthenticationException if user not found
     */
    @Transactional(readOnly = true)
    public User findByUserId(String userId) {
        log.debug("Finding user by ID: {}", userId);
        
        return userRepository.findByUserId(userId)
                .orElseThrow(() -> new AuthenticationException("User not found: " + userId));
    }

    /**
     * Get all users
     * 
     * @return List of all users
     */
    @Transactional(readOnly = true)
    public List<User> findAllUsers() {
        log.debug("Finding all users");
        return userRepository.findAll();
    }

    /**
     * Get all admin users
     * 
     * @return List of admin users
     */
    @Transactional(readOnly = true)
    public List<User> findAdminUsers() {
        log.debug("Finding admin users");
        return userRepository.findAdminUsers();
    }

    /**
     * Get all regular users
     * 
     * @return List of regular users
     */
    @Transactional(readOnly = true)
    public List<User> findRegularUsers() {
        log.debug("Finding regular users");
        return userRepository.findRegularUsers();
    }

    /**
     * Check if user exists
     * 
     * @param userId User ID to check
     * @return true if user exists
     */
    @Transactional(readOnly = true)
    public boolean userExists(String userId) {
        return userRepository.existsByUserId(userId);
    }
}