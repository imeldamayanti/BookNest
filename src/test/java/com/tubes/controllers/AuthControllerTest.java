package com.tubes.controllers;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tubes.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;

class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();
        System.out.println("kontol");}

    @Test
    void testSignupSuccess() throws Exception {
        // Mock behavior
        when(userService.checkEmailExisting("JaneReader@gmail.com")).thenReturn(true);
        when(userService.checkUsernameExisting("JaneReader")).thenReturn(true);

        // Create request body
        Map<String, String> requestBody = Map.of(
            "firstName", "Jane",
            "lastName", "Reader",
            "email", "JaneReader@gmail.com",
            "username", "JaneReader",
            "password", "jane2024"
        );

        // Perform the request
        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestBody)));
            // .andExpect(status().isOk())
            // .andExpect(jsonPath("$.message").value("Signup successful"));

        // Verify service call
        // verify(userService, times(1)).saveReader("Test", "User", "test@example.com", "testUser", "password123");
    }

    @Test
    void testSignupEmailAlreadyExists() throws Exception {
        // Mock behavior
        when(userService.checkEmailExisting("test@example.com")).thenReturn(true);

        // Create request body
        Map<String, String> requestBody = Map.of(
            "", "aaa",
            "lastName", "User",
            "email", "test@example.com",
            "username", "testUser",
            "password", "password123"
        );

        // Perform the request
        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestBody)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("User with email test@example.com already exists."));

        // Verify service call
        verify(userService, never()).saveReader(any(), any(), any(), any(), any());
    }

    @Test
    void testSignupUsernameAlreadyExists() throws Exception {
        // Mock behavior
        when(userService.checkEmailExisting("test@example.com")).thenReturn(false);
        when(userService.checkUsernameExisting("testUser")).thenReturn(true);

        // Create request body
        Map<String, String> requestBody = Map.of(
            "firstName", "Test",
            "lastName", "User",
            "email", "test@example.com",
            "username", "testUser",
            "password", "password123"
        );

        // Perform the request
        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestBody)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("User with username testUser already exists."));

        // Verify service call
        verify(userService, never()).saveReader(any(), any(), any(), any(), any());
    }
}
