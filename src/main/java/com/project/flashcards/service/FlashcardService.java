package com.project.flashcards.service;

import com.project.flashcards.model.Flashcard;
import com.project.flashcards.model.FlashcardSet;
import com.project.flashcards.model.User;
import com.project.flashcards.repository.FlashcardRepository;
import com.project.flashcards.repository.FlashcardSetRepository;
import com.project.flashcards.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.project.flashcards.model.AnswerOption;
import com.project.flashcards.model.FlashcardSetType;

import java.util.List;




@Service
public class FlashcardService {

	// wstrzykiwanie zależności
    private final FlashcardRepository flashcardRepo;
    private final FlashcardSetRepository setRepo;
    private final UserRepository userRepo;

    public FlashcardService(FlashcardRepository flashcardRepo, FlashcardSetRepository setRepo, UserRepository userRepo) {
        this.flashcardRepo = flashcardRepo;
        this.setRepo = setRepo;
        this.userRepo = userRepo;
    }

    
    // funkcja do pobierania listy fiszk z wybranego zestawu, jeśli zestaw należy do zalogowanego użytkownika
    public List<Flashcard> getFlashcards(String username, Long setId) {
        FlashcardSet set = getOwnedSet(username, setId);
        return flashcardRepo.findByFlashcardSet(set);
    }

    
    // funkcja do dodawania fiszki do bazy - standard
    public Flashcard addFlashcard(
            String username,
            Long setId,
            String question,
            String answer
    ) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Pytanie jest wymagane");
        }

        FlashcardSet set = getOwnedSet(username, setId);

        if (set.getType() != FlashcardSetType.STANDARD) {
            throw new IllegalArgumentException(
                    "Do tego zestawu należy dodać pytanie ABC"
            );
        }

        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("Odpowiedź jest wymagana");
        }

        Flashcard card = new Flashcard();
        card.setQuestion(question.trim());
        card.setAnswer(answer.trim());
        card.setFlashcardSet(set);

        return flashcardRepo.save(card);
    }

    // dodawanie fiszki - multiple choice
    public Flashcard addMultipleChoiceFlashcard(
            String username,
            Long setId,
            String question,
            List<String> answers,
            Integer correctAnswerIndex
    ) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Pytanie jest wymagane");
        }

        FlashcardSet set = getOwnedSet(username, setId);

        if (set.getType() != FlashcardSetType.MULTIPLE_CHOICE) {
            throw new IllegalArgumentException(
                    "Ten zestaw jest zestawem zwykłych fiszek"
            );
        }

        Integer requiredAnswerCount = set.getAnswerOptionCount();

        if (answers == null || answers.size() != requiredAnswerCount) {
            throw new IllegalArgumentException(
                    "Pytanie musi mieć dokładnie "
                            + requiredAnswerCount
                            + " odpowiedzi"
            );
        }

        for (int i = 0; i < answers.size(); i++) {
            if (answers.get(i) == null || answers.get(i).isBlank()) {
                char letter = (char) ('A' + i);

                throw new IllegalArgumentException(
                        "Odpowiedź " + letter + " jest wymagana"
                );
            }
        }

        if (correctAnswerIndex == null
                || correctAnswerIndex < 0
                || correctAnswerIndex >= answers.size()) {

            throw new IllegalArgumentException(
                    "Wybierz poprawną odpowiedź"
            );
        }

        Flashcard card = new Flashcard();
        card.setQuestion(question.trim());
        card.setAnswer(null);
        card.setFlashcardSet(set);

        for (int i = 0; i < answers.size(); i++) {
            AnswerOption option = new AnswerOption();

            option.setText(answers.get(i).trim());
            option.setPosition(i);
            option.setCorrect(i == correctAnswerIndex);

            card.addAnswerOption(option);
        }

        return flashcardRepo.save(card);
    }
    
    // funkcja do usuwania fiszki z zestawu, jeśli należy ona do zestawu zalogowanego użytkownika
    public void deleteFlashcard(String username, Long flashcardId) {
    	// pobranie fiszki
        Flashcard card = flashcardRepo.findById(flashcardId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono fiszki"));

        // ustalenie do jakiego zestawu należy
        FlashcardSet set = card.getFlashcardSet();
        
        // pobranie zalogowanego uzytkownika
        User owner = userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        // sprawdzenie czy fiszak ma zestaw, czy zestaw ma właściciela, czy właściciel zestawu to zalogowany uzytkownik
        if (set == null || set.getOwner() == null ||
                !set.getOwner().getId().equals(owner.getId())) {
            throw new SecurityException("Brak dostępu do tej fiszki");
        }

        // usunięcie fiszki 
        flashcardRepo.delete(card);
    }

    
    // metoda pomocnicza, zwraca zestaw fiszek tylko wtedy jeśli nalezy on do zalogowanego użytkownika
    private FlashcardSet getOwnedSet(String username, Long setId) {
    	
    	// pobranie zalogwanego użytkownika
        User owner = userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));
        
        // pobranie zestawu po id
        FlashcardSet set = setRepo.findById(setId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono zestawu"));

        // sprawdzenie czy owner setu == zalogowany użytkownik
        if (!set.getOwner().getId().equals(owner.getId())) {
            throw new SecurityException("Brak dostępu do zestawu");
        }

        return set;
    }
    
    // losowanie fiszek
    public List<Flashcard> getFlashcardsShuffled(String username, Long setId) {
        List<Flashcard> cards = getFlashcards(username, setId);
        java.util.Collections.shuffle(cards);
        return cards;
    }
    
    // edytowanie fiszek
    public void updateFlashcard(String username, Long flashcardId, String question, String answer) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Pytanie jest wymagane");
        }
        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("Odpowiedź jest wymagana");
        }

        Flashcard card = flashcardRepo.findById(flashcardId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono fiszki"));

        FlashcardSet set = card.getFlashcardSet();

        User owner = userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        if (set == null || set.getOwner() == null ||
                !set.getOwner().getId().equals(owner.getId())) {
            throw new SecurityException("Brak dostępu do tej fiszki");
        }

        card.setQuestion(question.trim());
        card.setAnswer(answer.trim());

        flashcardRepo.save(card);
    }


}
