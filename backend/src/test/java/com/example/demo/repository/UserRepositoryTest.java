package com.example.demo.repository;

import com.example.demo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// @DataJpaTest configure une base de données en mémoire (H2), Hibernate, 
// et les repositories Spring Data. Chaque test s'exécute dans une transaction qui est
// automatiquement annulée (rollback) à la fin du test pour laisser la base propre.
@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByUsername_ShouldReturnUser_WhenUserExists() {
        // Arrange
        User user = new User(null, "marcel", "marcel@example.com");
        userRepository.save(user);

        // Act
        Optional<User> found = userRepository.findByUsername("marcel");

        // Assert
        assertTrue(found.isPresent());
        assertEquals("marcel@example.com", found.get().getEmail());
        assertNotNull(found.get().getId()); // L'ID doit être auto-généré par la base
    }

    @Test
    void findByUsername_ShouldReturnEmpty_WhenUserDoesNotExist() {
        // Act
        Optional<User> found = userRepository.findByUsername("inconnu");

        // Assert
        assertFalse(found.isPresent());
    }
}
