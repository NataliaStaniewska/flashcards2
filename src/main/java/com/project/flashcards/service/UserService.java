package com.project.flashcards.service;

import com.project.flashcards.model.User;
import com.project.flashcards.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

	// wtrzykiwanie zależności
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    
    // rejestracja nowego uzytkownika 
    public User register(String username, String password) {

    	// walidacja wprowadzonych danych
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Nazwa uzytkownika jest wymagana");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Hasło jest wymagane");
        }

        
        // sprawdzenie czy nazwa użytkownika nie jest zajęta/uzytkownik już nie istnieje
        userRepository.findByUsername(username).ifPresent(u -> {
            throw new IllegalArgumentException("Użytkownik już istnieje");
        });

        // tworzenie obiektu
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(password);

        // zapisanie do bazy i zwrócenie obiektu
        return userRepository.save(user);
    }
}
