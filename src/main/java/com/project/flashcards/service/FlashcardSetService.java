package com.project.flashcards.service;

import com.project.flashcards.model.FlashcardSet;
import com.project.flashcards.model.User;
import com.project.flashcards.repository.FlashcardSetRepository;
import com.project.flashcards.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FlashcardSetService {
	
	
	// wstrzykiwanie zależności
    private final FlashcardSetRepository setRepo;
    private final UserRepository userRepo;

    public FlashcardSetService(FlashcardSetRepository setRepo, UserRepository userRepo) {
        this.setRepo = setRepo;
        this.userRepo = userRepo;
    }

    
    // funkcja pobierajaca listę zestawów na podstawie zalogowanego uzytkownika
    public List<FlashcardSet> getMySets(String username) {
        User owner = userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));
        return setRepo.findByOwner(owner);
    }

    
    // tworzenie nowego zestawu
    public FlashcardSet createSet(String username, String name) {
    	// nazwa nie może być pusta
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nazwa zestawu jest wymagana");
        }

        // pobranie zalogowanego użytkownika
        User owner = userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        
        // utworzenie setu
        FlashcardSet set = new FlashcardSet();
        set.setName(name.trim());
        set.setOwner(owner);

        // zapisanie do bazy i zwocenie zapisanego obiektu
        return setRepo.save(set);
    }

    // usuwanie zestawu
    public void deleteSet(String username, Long setId) {
    	
    	// pobranie zalogowanego użytkownika
        User owner = userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        // pobranie setu po id
        FlashcardSet set = setRepo.findById(setId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono zestawu"));

        // sprawdzenie czy zalogowany uzytkownik to właściciel
        if (set.getOwner() == null || !set.getOwner().getId().equals(owner.getId())) {
            throw new SecurityException("Brak dostępu do tego zestawu");
        }

        // usunięcie z bazy
        setRepo.delete(set);
    }
    // metoda do edycji zestawu
    public void updateSet(String username, Long setId, String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Nazwa zestawu jest wymagana");
        }

        User owner = userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        FlashcardSet set = setRepo.findById(setId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono zestawu"));

        if (set.getOwner() == null || !set.getOwner().getId().equals(owner.getId())) {
            throw new SecurityException("Brak dostępu do zestawu");
        }

        set.setName(newName.trim());
        setRepo.save(set);
    }

}
