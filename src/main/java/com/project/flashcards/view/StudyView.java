package com.project.flashcards.view;

import com.project.flashcards.model.Flashcard;
import com.project.flashcards.service.FlashcardService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;

@Route("sets/:setId/study")
@PageTitle("Nauka fiszek")
@PermitAll
public class StudyView extends VerticalLayout implements BeforeEnterObserver {

    private final FlashcardService flashcardService;

    private Long setId;
    private List<Flashcard> cards = new ArrayList<>();
    private int index = 0;

    private final H2 title = new H2("Tryb nauki");
    private final H3 question = new H3();
    private final Span answer = new Span();

    private final Button showAnswerBtn = new Button("Pokaż odpowiedź");
    private final Button knowBtn = new Button("Znam");
    private final Button dontKnowBtn = new Button("Nie znam");
    private final Button backBtn = new Button("Powrót do fiszek");

    public StudyView(FlashcardService flashcardService) {
        this.flashcardService = flashcardService;

        answer.getStyle().set("font-size", "18px");
        answer.setVisible(false);

 
        knowBtn.setVisible(false);
        dontKnowBtn.setVisible(false);

        showAnswerBtn.addClickListener(e -> {
            answer.setVisible(true);
            showAnswerBtn.setVisible(false);
            knowBtn.setVisible(true);
            dontKnowBtn.setVisible(true);
        });

        knowBtn.addClickListener(e -> nextCard());
        dontKnowBtn.addClickListener(e -> nextCard());

        backBtn.addClickListener(e ->
        getUI().ifPresent(ui -> ui.navigate("sets"))
        );


        add(title, question, answer,
                new HorizontalLayout(showAnswerBtn, knowBtn, dontKnowBtn),
                backBtn);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String raw = event.getRouteParameters().get("setId").orElse(null);
        if (raw == null) {
            event.forwardTo("sets");
            return;
        }

        try {
            setId = Long.valueOf(raw);
        } catch (NumberFormatException ex) {
            event.forwardTo("sets");
            return;
        }

        try {
            cards = flashcardService.getFlashcardsShuffled(getUsername(), setId);
        } catch (Exception ex) {
            Notification.show(ex.getMessage());
            event.forwardTo("sets");
            return;
        }

        index = 0;
        showCurrent();
    }

    private void showCurrent() {
        if (cards == null || cards.isEmpty()) {
            question.setText("Brak fiszek w zestawie.");
            answer.setText("");
            answer.setVisible(false);

            showAnswerBtn.setVisible(false);
            knowBtn.setVisible(false);
            dontKnowBtn.setVisible(false);
            return;
        }

        if (index >= cards.size()) {
            question.setText("Koniec! Przerobiono wszystkie fiszki ✅");
            answer.setText("");
            answer.setVisible(false);

            showAnswerBtn.setVisible(false);
            knowBtn.setVisible(false);
            dontKnowBtn.setVisible(false);
            return;
        }

        Flashcard current = cards.get(index);

        question.setText("Pytanie: " + current.getQuestion());
        answer.setText("Odpowiedź: " + current.getAnswer());
        answer.setVisible(false);

        showAnswerBtn.setVisible(true);
        knowBtn.setVisible(false);
        dontKnowBtn.setVisible(false);
    }

    private void nextCard() {
        index++;
        showCurrent();
    }

    private String getUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
