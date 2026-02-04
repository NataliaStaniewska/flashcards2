package com.project.flashcards.view;

import com.project.flashcards.service.FlashcardSetService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

@Route(value = "sets/new", layout = MainLayout.class)
@PageTitle("Nowy zestaw")
@PermitAll
public class NewSetView extends VerticalLayout {

    private final FlashcardSetService setService;
    private final TextField nameField = new TextField("Nazwa zestawu");

    public NewSetView(FlashcardSetService setService) {
        this.setService = setService;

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

        H2 title = new H2("Utwórz nowy zestaw");
        title.getStyle().set("margin", "0");

        // pole
        nameField.setWidthFull();
        nameField.setPlaceholder("Np. Angielski - lekcja 1");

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

    private void save() {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            setService.createSet(username, nameField.getValue());
            Notification.show("Zestaw utworzony");
            goBack();
        } catch (Exception ex) {
            Notification.show(ex.getMessage());
        }
    }

    private void goBack() {
        getUI().ifPresent(ui -> ui.navigate("sets"));
    }
}