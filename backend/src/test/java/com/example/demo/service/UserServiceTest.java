package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// L'extension MockitoExtension initialise automatiquement les mocks annotés par @Mock.
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    // InjectMocks crée une instance de la classe de test et y injecte les mocks créés (userRepository).
    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_ShouldThrowException_WhenUsernameTooShort() {
        // Arrange (Préparation)
        User user = new User(null, "abc", "test@example.com");

        // Act & Assert (Action et Vérification combinées avec JUnit 5)
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser(user);
        });

        assertEquals("Username must be at least 4 characters", exception.getMessage());
        
        // On vérifie que la méthode save() n'a JAMAIS été appelée car la validation a échoué.
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerUser_ShouldThrowException_WhenUsernameAlreadyExists() {
        // Arrange
        User user = new User(null, "alex", "alex@example.com");
        User existingUser = new User(1L, "alex", "existing@example.com");
        
        // Définition du comportement du mock : quand findByUsername("alex") est appelé, on renvoie existingUser.
        when(userRepository.findByUsername("alex")).thenReturn(Optional.of(existingUser));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerUser(user);
        });

        assertEquals("Username already taken", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerUser_ShouldRegisterSuccessfully_WhenDataIsValid() {
        // Arrange
        User user = new User(null, "alexandra", "alexandra@example.com");
        
        when(userRepository.findByUsername("alexandra")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(100L); // Simuler la génération de l'ID par la base de données
            return saved;
        });

        // Act
        User result = userService.registerUser(user);

        // Assert
        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals("alexandra", result.getUsername());
        
        // On s'assure que findByUsername et save ont bien été appelés une seule fois.
        verify(userRepository, times(1)).findByUsername("alexandra");
        verify(userRepository, times(1)).save(any(User.class));
    }
}
