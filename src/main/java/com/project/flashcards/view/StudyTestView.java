package com.project.flashcards.view;

import com.project.flashcards.model.Flashcard;
import com.project.flashcards.service.FlashcardService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;

@Route(value = "sets/:setId/study/test", layout = MainLayout.class)
@PageTitle("Nauka - test")
@PermitAll
public class StudyTestView extends VerticalLayout implements BeforeEnterObserver {

    private final FlashcardService flashcardService;

    private Long setId;
    private List<Flashcard> cards = new ArrayList<>();
    private int index = 0;
    private int points = 0;
    private boolean checked = false;

    // UI
    private final H2 title = new H2("Nauka: test");
    private final Paragraph progress = new Paragraph();
    private final H3 question = new H3();

    private final TextField answerField = new TextField("Twoja odpowiedź");

    private final Button checkBtn = new Button("Sprawdź");
    private final Button nextBtn = new Button("Następne");
    private final Button backBtn = new Button("Powrót do zestawów");

    private final H3 endTitle = new H3();
    private final Paragraph endResult = new Paragraph();

    public StudyTestView(FlashcardService flashcardService) {
        this.flashcardService = flashcardService;

        addClassName("page");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        VerticalLayout wrapper = new VerticalLayout();
        wrapper.addClassName("card");
        wrapper.setWidthFull();
        wrapper.setMaxWidth("800px");
        wrapper.setAlignItems(Alignment.CENTER);
        wrapper.setSpacing(true);

        title.getStyle().set("margin", "0");

        progress.getStyle().set("margin", "0");
        progress.getStyle().set("opacity", "0.8");

        question.getStyle().set("text-align", "center");
        question.getStyle().set("margin", "0");

        answerField.setWidthFull();
        answerField.setMaxWidth("600px");

        checkBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        nextBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        nextBtn.setEnabled(false);

        checkBtn.addClickListener(e -> checkAnswer());
        nextBtn.addClickListener(e -> nextQuestion());
        backBtn.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("sets")));

        HorizontalLayout actions = new HorizontalLayout(checkBtn, nextBtn);
        actions.setSpacing(true);

        endTitle.setVisible(false);
        endResult.setVisible(false);

        wrapper.add(title, progress, question, answerField, actions, endTitle, endResult, backBtn);
        add(wrapper);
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
        points = 0;
        checked = false;

        showQuestion();
    }

    private void showQuestion() {
        endTitle.setVisible(false);
        endResult.setVisible(false);

        if (cards == null || cards.isEmpty()) {
            progress.setText("");
            question.setText("Brak fiszek w zestawie.");

            answerField.setVisible(false);
            checkBtn.setVisible(false);
            nextBtn.setVisible(false);
            return;
        }

        if (index >= cards.size()) {
            progress.setText("");
            question.setText("Koniec!");

            answerField.setVisible(false);
            checkBtn.setVisible(false);
            nextBtn.setVisible(false);

            endTitle.setText("Podsumowanie");
            endResult.setText("Wynik: " + points + " / " + cards.size() + " punktów");

            endTitle.setVisible(true);
            endResult.setVisible(true);
            return;
        }

        Flashcard current = cards.get(index);

        progress.setText("Pytanie " + (index + 1) + " z " + cards.size());
        question.setText(current.getQuestion());

        answerField.setVisible(true);
        checkBtn.setVisible(true);
        nextBtn.setVisible(true);

        answerField.setValue("");
        checked = false;

        checkBtn.setEnabled(true);
        nextBtn.setEnabled(false);
    }

    private void checkAnswer() {
        if (checked) return;
        if (index >= cards.size()) return;

        Flashcard current = cards.get(index);

        String userAnswer = answerField.getValue() == null ? "" : answerField.getValue().trim();
        String correctAnswer = current.getAnswer() == null ? "" : current.getAnswer().trim();

        boolean ok = userAnswer.equalsIgnoreCase(correctAnswer);

        if (ok) {
            points++;
            Notification.show("Dobrze! +1 punkt");
        } else {
            Notification.show("Źle. Poprawna odpowiedź: " + correctAnswer);
        }

        checked = true;
        checkBtn.setEnabled(false);
        nextBtn.setEnabled(true);
    }

    private void nextQuestion() {
        index++;
        showQuestion();
    }

    private String getUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
