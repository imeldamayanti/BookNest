package com.tubes.controllers;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import com.tubes.service.UserService;

class AuthControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // Initialize mocks
    }

    @Test
    void testSignup_EmailAlreadyExists() throws Exception {
        // Mock data
        Map<String, String> request = Map.of(
            "firstName", "Jane",
            "lastName", "Reader",
            "email", "JaneReader@gmail.com",
            "username", "JaneReader",
            "password", "jane2024"
        );

        // Mock behavior
        when(userService.checkEmailExisting("JaneReader@gmail.com")).thenReturn(true);

        // Call the method
        ResponseEntity<?> response = authController.signup(request);

        // Verify results
        assertEquals(400, response.getStatusCodeValue());
        assertEquals("User with email JaneReader@gmail.com already exists.", 
                     ((Map<?, ?>) response.getBody()).get("message"));

        verify(userService, times(1)).checkEmailExisting("JaneReader@gmail.com");
        verifyNoMoreInteractions(userService);
    }

    @Test
    void testSignup_UsernameAlreadyExists() throws Exception {
        // Mock data
        Map<String, String> request = Map.of(
            "firstName", "Jane",
            "lastName", "Reader",
            "email", "JaneReader@gmail.com",
            "username", "JaneReader",
            "password", "jane2024"
        );

        // Mock behavior
        when(userService.checkEmailExisting("JaneReader@gmail.com")).thenReturn(false);
        when(userService.checkUsernameExisting("JaneReader@gmail.com")).thenReturn(true);

        // Call the method
        ResponseEntity<?> response = authController.signup(request);

        // Verify results
        assertEquals(400, response.getStatusCodeValue());
        assertEquals("User with username JaneReader already exists.", 
                     ((Map<?, ?>) response.getBody()).get("message"));

        verify(userService, times(1)).checkEmailExisting("JaneReader@gmail.com");
        verify(userService, times(1)).checkUsernameExisting("JaneReader@gmail.com");
        verifyNoMoreInteractions(userService);
    }

    @Test
    void testSignup_Success() throws Exception {
        // Mock data
        Map<String, String> request = Map.of(
            "firstName", "Jane",
            "lastName", "Reader",
            "email", "JaneReader@gmail.com",
            "username", "JaneReader",
            "password", "jane2024"
        );

        // Mock behavior
        when(userService.checkEmailExisting("JaneReader@gmail.com")).thenReturn(false);
        when(userService.checkUsernameExisting("JaneReader@gmail.com")).thenReturn(false);

        // Call the method
        ResponseEntity<?> response = authController.signup(request);

        // Verify results
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Signup successful", ((Map<?, ?>) response.getBody()).get("message"));

        verify(userService, times(1)).checkEmailExisting("JaneReader@gmail.com");
        verify(userService, times(1)).checkUsernameExisting("JaneReader@gmail.com");
        verify(userService, times(1)).saveReader("Jane", "Reader", "JaneReader@gmail.com", "JaneReader", "jane2024");
    }

    @Test
    void testSignup_ExceptionDuringSaving() throws Exception {
        // Mock data
        Map<String, String> request = Map.of(
            "firstName", "Jane",
            "lastName", "Reader",
            "email", "JaneReader@gmail.com",
            "username", "JaneReader",
            "password", "jane2024"
        );

        // Mock behavior
        when(userService.checkEmailExisting("JaneReader@gmail.com")).thenReturn(false);
        when(userService.checkUsernameExisting("JaneReader@gmail.com")).thenReturn(false);
        doThrow(new RuntimeException("Database error")).when(userService).saveReader(
            "Jane", "Reader", "JaneReader@gmail.com", "JaneReader", "jane2024"
        );

        // Call the method
        ResponseEntity<?> response = authController.signup(request);

        // Verify results
        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Database error", ((Map<?, ?>) response.getBody()).get("message"));

        verify(userService, times(1)).checkEmailExisting("JaneReader@gmail.com");
        verify(userService, times(1)).checkUsernameExisting("JaneReader@gmail.com");
        verify(userService, times(1)).saveReader("Jane", "Reader", "JaneReader@gmail.com", "JaneReader", "jane2024");
    }
}
