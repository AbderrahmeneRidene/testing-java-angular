package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    // L'injection par constructeur est recommandée car elle facilite les tests unitaires sans framework de conteneur d'IoC.
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(User user) {
        if (user.getUsername() == null || user.getUsername().trim().length() < 4) {
            throw new IllegalArgumentException("Username must be at least 4 characters");
        }

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already taken");
        }

        return userRepository.save(user);
    }
}
