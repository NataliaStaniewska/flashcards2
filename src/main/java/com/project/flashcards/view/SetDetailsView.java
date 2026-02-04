package com.project.flashcards.view;

import com.project.flashcards.model.Flashcard;
import com.project.flashcards.service.FlashcardService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Route(value = "sets/:setId", layout = MainLayout.class)
@PageTitle("Fiszki")
@PermitAll
public class SetDetailsView extends VerticalLayout implements BeforeEnterObserver {

    private final FlashcardService flashcardService;

    private final Grid<Flashcard> grid = new Grid<>(Flashcard.class, false);
    private Long setId;

    // formularz dodawania
    private final TextArea questionField = new TextArea("Pytanie");
    private final TextArea answerField = new TextArea("Odpowiedź");

    public SetDetailsView(FlashcardService flashcardService) {
        this.flashcardService = flashcardService;

        // strona
        addClassName("page");
        setWidthFull();
        setAlignItems(Alignment.CENTER);

        // karta - cała zawartość
        VerticalLayout card = new VerticalLayout();
        card.addClassName("card");
        card.setWidthFull();
        card.setMaxWidth("1100px");
        card.setSpacing(true);

        // nagłówek + przycisk powrotu
        H2 title = new H2("Fiszki w zestawie");
        title.getStyle().set("margin", "0");

        Button backBtn = new Button("Powrót do zestawów", e ->
                getUI().ifPresent(ui -> ui.navigate("sets"))
        );
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout header = new HorizontalLayout(title, backBtn);
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.expand(title);

        // grid
        grid.addColumn(Flashcard::getQuestion)
                .setHeader("Pytanie")
                .setFlexGrow(1);

        grid.addColumn(Flashcard::getAnswer)
                .setHeader("Odpowiedź")
                .setFlexGrow(1);

        grid.addComponentColumn(cardItem -> {
            Button edit = new Button("Edytuj", e ->
                    getUI().ifPresent(ui -> ui.navigate("flashcards/" + cardItem.getId() + "/edit"))
            );

            Button delete = new Button("Usuń", e -> {
                try {
                    flashcardService.deleteFlashcard(getUsername(), cardItem.getId());
                    Notification.show("Usunięto fiszkę");
                    refresh();
                } catch (Exception ex) {
                    Notification.show(ex.getMessage());
                }
            });
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR);

            HorizontalLayout actions = new HorizontalLayout(edit, delete);
            actions.setSpacing(true);
            return actions;
        }).setHeader("Akcje").setAutoWidth(true);

        grid.setWidthFull();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_COLUMN_BORDERS);

        // sekcja z przyciskiem dodawania
        H3 addTitle = new H3("Dodaj nową fiszkę");
        addTitle.getStyle().set("margin", "0");

        questionField.setWidthFull();
        questionField.setMinHeight("120px");
        questionField.setPlaceholder("Np. Jakie miasto jest stolicą Polski?");

        answerField.setWidthFull();
        answerField.setMinHeight("120px");
        answerField.setPlaceholder("Np. Warszawa");

        // układ obok siebie (jak w edycji)
        FormLayout form = new FormLayout();
        form.setWidthFull();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("700px", 2)
        );
        form.add(questionField, answerField);

        Button addBtn = new Button("Dodaj fiszkę", e -> addFlashcard());
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout formActions = new HorizontalLayout(addBtn);
        formActions.setWidthFull();
        formActions.setJustifyContentMode(JustifyContentMode.END);

        VerticalLayout addSection = new VerticalLayout(addTitle, form, formActions);
        addSection.setPadding(false);
        addSection.setSpacing(true);

        card.add(header, grid, addSection);
        add(card);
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
            setId = Long.valueOf(raw);
            refresh();
        } catch (NumberFormatException ex) {
            Notification.show("Nieprawidłowe ID zestawu");
            event.forwardTo("sets");
        }
    }

    private void addFlashcard() {
        try {
            flashcardService.addFlashcard(
                    getUsername(),
                    setId,
                    questionField.getValue(),
                    answerField.getValue()
            );
            Notification.show("Dodano fiszkę");

            questionField.clear();
            answerField.clear();
            refresh();
        } catch (Exception ex) {
            Notification.show(ex.getMessage());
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
