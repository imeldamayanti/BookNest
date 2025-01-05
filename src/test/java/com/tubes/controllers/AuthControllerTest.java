package com.tubes.controllers;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.tubes.service.UserService;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;
    

    @Test
    void shouldReturnBadRequestIfEmailExists() throws Exception {
        Mockito.when(userService.checkEmailExisting("JaneReader@gmail.com")).thenReturn(true);

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "firstName": "Jane",
                        "lastName": "Reader",
                        "email": "JaneReader@gmail.com",
                        "username": "JaneReader",
                        "password": "lolol"
                    }
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User with email JaneReader@gmail.com already exists."));
    }

    @Test
    void shouldSignupSuccessfully() throws Exception {
        Mockito.when(userService.checkEmailExisting("JaneReader@gmail.com")).thenReturn(false);
        Mockito.when(userService.checkUsernameExisting("JaneReader")).thenReturn(false);
        Mockito.doNothing().when(userService).saveReader(
                "Jane", "Reader", "JaneReader@gmail.com", "JaneReader", "jane2024"
        );

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "firstName": "Jane",
                        "lastName": "Reader",
                        "email": "JaneReader@gmail.com",
                        "username": "JaneReader",
                        "password": "jane2024"
                    }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Signup successful"));
    }
}
