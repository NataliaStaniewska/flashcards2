package com.project.flashcards.view;

import com.project.flashcards.model.Flashcard;
import com.project.flashcards.service.FlashcardService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Route("sets/:setId")
@PageTitle("Fiszki")
@PermitAll
public class SetDetailsView extends VerticalLayout implements BeforeEnterObserver {

    private final FlashcardService flashcardService;
    private final Grid<Flashcard> grid = new Grid<>(Flashcard.class, false);
    private Long setId;

    public SetDetailsView(FlashcardService flashcardService) {
        this.flashcardService = flashcardService;

        add(new H2("Fiszki w zestawie"));

        grid.addColumn(Flashcard::getQuestion).setHeader("Pytanie").setAutoWidth(true);
        grid.addColumn(Flashcard::getAnswer).setHeader("Odpowiedź").setAutoWidth(true);

        grid.addComponentColumn(card -> new Button("Usuń", e -> {
            try {
                flashcardService.deleteFlashcard(getUsername(), card.getId());
                refresh();
            } catch (Exception ex) {
                Notification.show(ex.getMessage());
            }
        })).setHeader("Akcje");

        add(grid);

        TextArea question = new TextArea("Pytanie");
        TextArea answer = new TextArea("Odpowiedź");

        Button addBtn = new Button("Dodaj fiszkę", e -> {
            try {
                flashcardService.addFlashcard(getUsername(), setId, question.getValue(), answer.getValue());
                question.clear();
                answer.clear();
                refresh();
            } catch (Exception ex) {
                Notification.show(ex.getMessage());
            }
        });

        Button back = new Button("Powrót", e ->
                getUI().ifPresent(ui -> ui.navigate("sets"))
        );

        add(question, answer, addBtn, back);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String raw = event.getRouteParameters().get("setId").orElse(null);
        if (raw == null) {
            Notification.show("Brak ID zestawu w adresie");
            event.forwardTo("sets");
            return;
        }

        try {
            this.setId = Long.valueOf(raw);
            refresh();
        } catch (NumberFormatException ex) {
            Notification.show("Nieprawidłowe ID zestawu");
            event.forwardTo("sets");
        }
    }

    private void refresh() {
        List<Flashcard> cards = flashcardService.getFlashcards(getUsername(), setId);
        grid.setItems(cards);
    }

    private String getUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
