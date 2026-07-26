package com.project.flashcards.view;

import com.project.flashcards.model.Flashcard;
import com.project.flashcards.repository.FlashcardRepository;
import com.project.flashcards.service.FlashcardService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

@Route(value = "flashcards/:id/edit", layout = MainLayout.class)
@PageTitle("Edytuj fiszkę")
@PermitAll
public class EditFlashcardView extends VerticalLayout implements BeforeEnterObserver {

    private final FlashcardService flashcardService;
    private final FlashcardRepository flashcardRepo;

    private Long flashcardId;
    private Long setIdForBack;

    private final TextArea questionField = new TextArea("Pytanie");
    private final TextArea answerField = new TextArea("Odpowiedź");

    public EditFlashcardView(FlashcardService flashcardService, FlashcardRepository flashcardRepo) {
        this.flashcardService = flashcardService;
        this.flashcardRepo = flashcardRepo;

        // strona
        addClassName("page");
        setWidthFull();
        setAlignItems(Alignment.CENTER);

        // karta
        VerticalLayout card = new VerticalLayout();
        card.addClassName("card");
        card.setWidthFull();
        card.setMaxWidth("720px");
        card.setSpacing(true);

        H2 title = new H2("Edytuj fiszkę");
        title.getStyle().set("margin", "0");

        // pola
        questionField.setWidthFull();
        questionField.setMinHeight("90px");

        answerField.setWidthFull();
        answerField.setMinHeight("90px");

        FormLayout form = new FormLayout();
        form.setWidthFull();
        form.add(questionField, answerField);

        // przyciski
        Button save = new Button("Zapisz");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> save());

        Button cancel = new Button("Anuluj");
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        cancel.addClickListener(e -> goBack());

        HorizontalLayout actions = new HorizontalLayout(save, cancel);
        actions.setSpacing(true);

        card.add(title, form, actions);
        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String raw = event.getRouteParameters().get("id").orElse(null);
        if (raw == null) {
            event.forwardTo("sets");
            return;
        }

        try {
            flashcardId = Long.valueOf(raw);
        } catch (NumberFormatException ex) {
            event.forwardTo("sets");
            return;
        }

        Flashcard card = flashcardRepo.findById(flashcardId).orElse(null);
        if (card == null) {
            Notification.show("Nie znaleziono fiszki");
            event.forwardTo("sets");
            return;
        }

        // wypełnienie pól
        questionField.setValue(card.getQuestion() == null ? "" : card.getQuestion());
        answerField.setValue(card.getAnswer() == null ? "" : card.getAnswer());

        // ID zestawu do powrotu
        if (card.getFlashcardSet() != null) {
            setIdForBack = card.getFlashcardSet().getId();
        }
    }

    private void save() {
        try {
            flashcardService.updateFlashcard(
                    getUsername(),
                    flashcardId,
                    questionField.getValue(),
                    answerField.getValue()
            );

            Notification.show("Zapisano zmiany");
            goBack();
        } catch (Exception ex) {
            Notification.show(ex.getMessage());
        }
    }

    private void goBack() {
        if (setIdForBack != null) {
            getUI().ifPresent(ui -> ui.navigate("sets/" + setIdForBack));
        } else {
            getUI().ifPresent(ui -> ui.navigate("sets"));
        }
    }

    private String getUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
