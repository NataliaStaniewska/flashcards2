package com.project.flashcards.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "flashcards")
public class Flashcard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String question;

    // bedzie null dla quizu
    @Column
    private String answer;



    @ManyToOne(optional = false)
    @JoinColumn(name = "flashcard_set_id")
    private FlashcardSet flashcardSet;


    // relacja jedna fiszka many odpowiedzi z encji AnswerOption
    // puste dla zyklej, dla abc zawiera odp a-e
    @OneToMany(
            mappedBy = "flashcard",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )

    @OrderBy("position ASC") // odp beda pobierane posnoco wg pola position zeby bylo ABC po kolei
    private List<AnswerOption> answerOptions = new ArrayList<>();




    // gettery i settery
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public FlashcardSet getFlashcardSet() { return flashcardSet; }
    public void setFlashcardSet(FlashcardSet flashcardSet) { this.flashcardSet = flashcardSet; }
}
