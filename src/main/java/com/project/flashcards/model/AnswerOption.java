package com.project.flashcards.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

// to bedzie reprezentowac opcje odpowiedzi

@Entity
@Table(
        name = "answer_options",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"flashcard_id", "position"}
                )
        }
)
public class AnswerOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String text;

    // to okresla czy jest A, B, C itd
    @Column(nullable = false)
    private int position;

    // okresla czy odp jest poprawna
    @Column(nullable=false)
    private boolean correct;

    // polaczenie z fiszka
    @ManyToOne(optional = false)
    @JoinColumn(name = "flashcard_id")
    private Flashcard flashcard;


    // getters and setters
    public Long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public int getPosition() {
        return position;
    }

    public boolean isCorrect() {
        return correct;
    }

    public Flashcard getFlashcard() {
        return flashcard;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

    public void setFlashcard(Flashcard flashcard) {
        this.flashcard = flashcard;
    }
}
