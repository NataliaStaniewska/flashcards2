package com.project.flashcards;


import com.project.flashcards.model.User;
import com.project.flashcards.repository.UserRepository;
import com.project.flashcards.service.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Sprawdzenie czy rejestracja koduje hasło i zapisuje użytkownika

class UserServiceTest {

    @Test
    void register_shouldEncodePassword_andSaveUser() {
    	
    	// tworzenie mocków z repo i szyfrowaniem
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        // ustalenie zachowania mocków. Udaj, że użytkownika nie ma w bazie a zakodowane haslo to...
        when(userRepository.findByUsername("natalia")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass123")).thenReturn("ENC(pass123)");

        // sumulacja zapisu w bazie
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserService userService = new UserService(userRepository, passwordEncoder);

        // wywołanie testowanej metody
        User saved = userService.register("natalia", "pass123");

        // sprawdzanie oczekiwanych wyników
        assertEquals(1L, saved.getId());
        assertEquals("natalia", saved.getUsername());
        assertEquals("ENC(pass123)", saved.getPassword());

        // sprawdzenie czy encoder i save bylo bylo wywolane
        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("pass123");
    }
}

