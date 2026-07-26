package com.project.flashcards;


import com.project.flashcards.model.Flashcard;
import com.project.flashcards.model.FlashcardSet;
import com.project.flashcards.model.User;
import com.project.flashcards.repository.FlashcardRepository;
import com.project.flashcards.repository.FlashcardSetRepository;
import com.project.flashcards.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.project.flashcards.service.FlashcardService;

// sprawdzamy czy user nie moze usunać cudzej fiszki 

class FlashcardServiceDeleteTest {

    @Test
    void deleteFlashcard_shouldThrowSecurityException_whenNotOwner() {
        
    	// mocki repozytorów
        FlashcardRepository flashcardRepo = mock(FlashcardRepository.class);
        FlashcardSetRepository setRepo = mock(FlashcardSetRepository.class);
        UserRepository userRepo = mock(UserRepository.class);

        FlashcardService service = new FlashcardService(flashcardRepo, setRepo, userRepo);

        // przygotowanie danych użytkownika ownera, setu, fiszki
        User realOwner = new User();
        realOwner.setId(100L);

        FlashcardSet set = new FlashcardSet();
        set.setOwner(realOwner);

        Flashcard card = new Flashcard();
        card.setId(5L);
        card.setFlashcardSet(set);

        // zalogowany user - inny niż właściciel
        User loggedUser = new User();
        loggedUser.setId(200L);

        
        // ustawienie zachowania repozytoriów - fiszka i zalogowany user istnieją
        when(flashcardRepo.findById(5L)).thenReturn(Optional.of(card));
        when(userRepo.findByUsername("natalia")).thenReturn(Optional.of(loggedUser));

        // usuwamy i sprawdzamy czy jest rzucony wyjątek
        SecurityException ex = assertThrows(SecurityException.class, () ->
                service.deleteFlashcard("natalia", 5L)
        );

        // sprawdzamy czy treść komunikatu się zgadza
        assertEquals("Brak dostępu do tej fiszki", ex.getMessage());
        // upewniamy sie, ze delete nie nastąpił
        verify(flashcardRepo, never()).delete(any());
    }
}

