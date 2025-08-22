package com.carddemo.service;

import com.carddemo.exception.ValidationException;
import com.carddemo.model.User;
import com.carddemo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testValidLogin() {
        User user = new User();
        user.setUserId("USER0001");
        user.setPassword("PASSWORD");
        user.setUserType("U");

        when(userRepository.findByUserId("USER0001")).thenReturn(Optional.of(user));

        String result = authenticationService.authenticate("USER0001", "PASSWORD");
        assertEquals("U", result);
    }

    @Test
    void testInvalidPassword() {
        User user = new User();
        user.setUserId("USER0001");
        user.setPassword("PASSWORD");

        when(userRepository.findByUserId("USER0001")).thenReturn(Optional.of(user));

        assertThrows(ValidationException.class, () -> 
            authenticationService.authenticate("USER0001", "WRONG"));
    }

    @Test
    void testUserNotFound() {
        when(userRepository.findByUserId("INVALID")).thenReturn(Optional.empty());

        assertThrows(ValidationException.class, () -> 
            authenticationService.authenticate("INVALID", "PASSWORD"));
    }
}