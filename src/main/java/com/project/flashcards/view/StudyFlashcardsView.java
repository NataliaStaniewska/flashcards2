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
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;

@Route(value = "sets/:setId/study/flashcards", layout = MainLayout.class)
@PageTitle("Nauka - fiszki")
@PermitAll
public class StudyFlashcardsView extends VerticalLayout implements BeforeEnterObserver {

    private final FlashcardService flashcardService;

    private Long setId;
    private List<Flashcard> cards = new ArrayList<>();
    private int index = 0;

    private int knownCount = 0;

    private boolean showingAnswer = false;
    private boolean answerWasShown = false;

    // UI
    private final H2 title = new H2("Nauka: fiszki");
    private final Paragraph progress = new Paragraph();

    private final VerticalLayout cardBox = new VerticalLayout();
    private final H3 mainText = new H3();
    private final Paragraph hintText = new Paragraph();

    private final Button knowBtn = new Button("Znam");
    private final Button dontKnowBtn = new Button("Nie znam");
    private final HorizontalLayout buttons = new HorizontalLayout(knowBtn, dontKnowBtn);

    private final H3 endTitle = new H3();
    private final Paragraph endResult = new Paragraph();

    private final Button backBtn = new Button("Powrót do zestawów");

    public StudyFlashcardsView(FlashcardService flashcardService) {
        this.flashcardService = flashcardService;

        addClassName("page");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        // karta główna
        VerticalLayout wrapper = new VerticalLayout();
        wrapper.addClassName("card");
        wrapper.setWidthFull();
        wrapper.setMaxWidth("800px");
        wrapper.setAlignItems(Alignment.CENTER);
        wrapper.setSpacing(true);

        title.getStyle().set("margin", "0");

        progress.getStyle().set("margin", "0");
        progress.getStyle().set("opacity", "0.8");

        // karta fiszki
        cardBox.setWidthFull();
        cardBox.setMaxWidth("700px");
        cardBox.getStyle().set("padding", "28px");
        cardBox.getStyle().set("border-radius", "16px");
        cardBox.getStyle().set("box-shadow", "0 10px 24px rgba(0,0,0,0.10)");
        cardBox.getStyle().set("background", "var(--lumo-base-color)");
        cardBox.getStyle().set("cursor", "pointer");
        cardBox.getStyle().set("text-align", "center");

        cardBox.setAlignItems(Alignment.CENTER);
        cardBox.setSpacing(true);

        hintText.getStyle().set("margin", "0");
        hintText.getStyle().set("opacity", "0.75");

        cardBox.add(mainText, hintText);
        cardBox.addClickListener(e -> toggle());

        // przyciski
        knowBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dontKnowBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        buttons.setSpacing(true);
        buttons.setVisible(false);

        knowBtn.addClickListener(e -> {
            knownCount++;
            next();
        });
        dontKnowBtn.addClickListener(e -> next());

        // koniec
        endTitle.setVisible(false);
        endResult.setVisible(false);

        // powrót
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        backBtn.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("sets")));

        wrapper.add(title, progress, cardBox, buttons, endTitle, endResult, backBtn);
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
        knownCount = 0;
        showingAnswer = false;
        answerWasShown = false;

        showCurrent();
    }

    private void showCurrent() {
        endTitle.setVisible(false);
        endResult.setVisible(false);

        if (cards == null || cards.isEmpty()) {
            progress.setText("");
            mainText.setText("Brak fiszek w zestawie.");
            hintText.setText("");
            buttons.setVisible(false);
            return;
        }

        if (index >= cards.size()) {
            progress.setText("");
            mainText.setText("Koniec!");

            hintText.setText("");
            buttons.setVisible(false);

            endTitle.setText("Podsumowanie");
            endResult.setText("Wynik: " + knownCount + " / " + cards.size() + " punktów");

            endTitle.setVisible(true);
            endResult.setVisible(true);
            return;
        }

        progress.setText("Fiszka " + (index + 1) + " z " + cards.size());

        Flashcard current = cards.get(index);
        mainText.setText(current.getQuestion());
        hintText.setText("Kliknij, aby zobaczyć odpowiedź");

        showingAnswer = false;
        answerWasShown = false;

        buttons.setVisible(false);
    }

    private void toggle() {
        if (cards == null || cards.isEmpty()) return;
        if (index >= cards.size()) return;

        Flashcard current = cards.get(index);

        if (!showingAnswer) {
            showingAnswer = true;
            answerWasShown = true;

            mainText.setText(current.getAnswer());
            hintText.setText("Kliknij, aby wrócić do pytania");
            buttons.setVisible(true);
        } else {
            showingAnswer = false;

            mainText.setText(current.getQuestion());
            hintText.setText("Kliknij, aby zobaczyć odpowiedź");
            buttons.setVisible(answerWasShown);
        }
    }

    private void next() {
        index++;
        showCurrent();
    }

    private String getUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
