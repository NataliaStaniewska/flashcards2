package com.project.flashcards.view;

import com.project.flashcards.model.FlashcardSet;
import com.project.flashcards.repository.FlashcardSetRepository;
import com.project.flashcards.service.FlashcardSetService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

@Route(value = "sets/:setId/edit", layout = MainLayout.class)
@PageTitle("Edytuj zestaw")
@PermitAll
public class EditSetView extends VerticalLayout implements BeforeEnterObserver {

    private final FlashcardSetService setService;
    private final FlashcardSetRepository setRepo;

    private Long setId;

    private final TextField nameField = new TextField("Nazwa zestawu");

    public EditSetView(FlashcardSetService setService, FlashcardSetRepository setRepo) {
        this.setService = setService;
        this.setRepo = setRepo;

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

        H2 title = new H2("Edytuj zestaw");
        title.getStyle().set("margin", "0");

        // pole
        nameField.setWidthFull();
        nameField.setPlaceholder("Np. Angielski - rozdział 1");

        FormLayout form = new FormLayout();
        form.setWidthFull();
        form.add(nameField);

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

        FlashcardSet set = setRepo.findById(setId).orElse(null);
        if (set == null) {
            Notification.show("Nie znaleziono zestawu");
            event.forwardTo("sets");
            return;
        }

        nameField.setValue(set.getName() == null ? "" : set.getName());
    }

    private void save() {
        try {
            setService.updateSet(getUsername(), setId, nameField.getValue());
            Notification.show("Zapisano zmiany");
            goBack();
        } catch (Exception ex) {
            Notification.show(ex.getMessage());
        }
    }

    private void goBack() {
        getUI().ifPresent(ui -> ui.navigate("sets"));
    }

    private String getUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}