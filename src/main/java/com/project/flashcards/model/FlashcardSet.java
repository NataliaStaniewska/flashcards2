package com.project.flashcards.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

@Entity
@Table(name = "flashcard_sets")
public class FlashcardSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;

    // set type
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FlashcardSetType type = FlashcardSetType.STANDARD;

    // filend that holds answer count
    // null for standard, 3 for abc, 4 for abcd, 5 for abcde
    @Min(3)
    @Max(5)
    private Integer answerOptionCount;

    @OneToMany(mappedBy = "flashcardSet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Flashcard> flashcards;

    // gettery i settery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }


    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public List<Flashcard> getFlashcards() { return flashcards; }
    public void setFlashcards(List<Flashcard> flashcards) { this.flashcards = flashcards; }


    public FlashcardSetType getType() {
        return type;
    }

    public Integer getAnswerOptionCount() {
        return answerOptionCount;
    }

    public void setType(FlashcardSetType type) {
        this.type = type;
    }

    public void setAnswerOptionCount(Integer answerOptionCount) {
        this.answerOptionCount = answerOptionCount;
    }
}
