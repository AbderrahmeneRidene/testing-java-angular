package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @WebMvcTest configure uniquement la couche Web (les contrôleurs, filtres, Jackson, etc.)
// et n'initialise pas tout le contexte Spring, ce qui rend le test très rapide.
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // @MockBean remplace ou ajoute un bean sous forme de mock dans le contexte Spring.
    // Ici, on mock le UserService car le contrôleur en dépend.
    @MockBean
    private UserService userService;

    @Test
    void register_ShouldReturnCreated_WhenUserIsValid() throws Exception {
        // Arrange
        User inputUser = new User(null, "johndoe", "john@example.com");
        User savedUser = new User(1L, "johndoe", "john@example.com");

        when(userService.registerUser(any(User.class))).thenReturn(savedUser);

        // Act & Assert
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputUser)))
                .andExpect(status().isCreated()) // HTTP 201
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("johndoe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    void register_ShouldReturnBadRequest_WhenServiceThrowsIllegalArgumentException() throws Exception {
        // Arrange
        User inputUser = new User(null, "bad", "bad@example.com");

        when(userService.registerUser(any(User.class)))
                .thenThrow(new IllegalArgumentException("Username must be at least 4 characters"));

        // Act & Assert
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputUser)))
                .andExpect(status().isBadRequest()) // HTTP 400
                .andExpect(content().string("Username must be at least 4 characters"));
    }
}
