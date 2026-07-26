package com.project.flashcards;


import com.project.flashcards.repository.FlashcardRepository;
import com.project.flashcards.repository.FlashcardSetRepository;
import com.project.flashcards.repository.UserRepository;
import com.project.flashcards.service.FlashcardService;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// sprawdzamy, czy wyrzuci wyjatek jesli pytanie jest puste
class FlashcardServiceTest {

    @Test
    void addFlashcard_shouldThrow_whenQuestionIsBlank() {
        // mocki repozytoriów bo serwis ich wymaga w konstruktorze 
        FlashcardRepository flashcardRepo = mock(FlashcardRepository.class);
        FlashcardSetRepository setRepo = mock(FlashcardSetRepository.class);
        UserRepository userRepo = mock(UserRepository.class);

        // utworzenie serwisu
        FlashcardService service = new FlashcardService(flashcardRepo, setRepo, userRepo);

        // sprawdzamy, czy rzuci wyjatek
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.addFlashcard("user", 1L, "   ", "odpowiedz")
        );

        // sprawdzamy czy komunikat się zgadza
        assertEquals("Pytanie jest wymagane", ex.getMessage());
        // sprawdzamy czy sie nic nie próbowało zapisać
        verifyNoInteractions(flashcardRepo);
    }
}
