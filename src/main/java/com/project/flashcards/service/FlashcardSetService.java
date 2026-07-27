package com.project.flashcards.service;

import com.project.flashcards.model.FlashcardSet;
import com.project.flashcards.model.User;
import com.project.flashcards.repository.FlashcardSetRepository;
import com.project.flashcards.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.project.flashcards.model.FlashcardSetType;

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
    public FlashcardSet createSet(String username, String name, FlashcardSetType type, Integer answerOptionCount) {
    	// nazwa nie może być pusta
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nazwa zestawu jest wymagana");
        }

        //typ tez nie moze byc pusty
        if(type==null){
            throw new IllegalArgumentException("Rodzaj zestawu jest wymagany");
        }

        if(type == FlashcardSetType.MULTIPLE_CHOICE){
            if (answerOptionCount==null || answerOptionCount<3 || answerOptionCount>5){
                throw new IllegalArgumentException("Liczba musi byc 3,4 lub 5");
            }
        }
        else{
            answerOptionCount = null;
        }

        // pobranie zalogowanego użytkownika
        User owner = userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        
        // utworzenie setu
        FlashcardSet set = new FlashcardSet();
        set.setName(name.trim());
        set.setOwner(owner);
        set.setType(type);
        set.setAnswerOptionCount(answerOptionCount);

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
