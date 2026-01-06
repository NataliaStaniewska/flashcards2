package com.project.flashcards.view;

import com.project.flashcards.service.FlashcardSetService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

@Route("sets/new")
@PageTitle("Nowy zestaw")
@PermitAll
public class NewSetView extends VerticalLayout {

    public NewSetView(FlashcardSetService setService) {
        add(new H2("Utwórz nowy zestaw"));

        TextField name = new TextField("Nazwa zestawu");
        name.setWidth("320px");

        Button save = new Button("Zapisz", e -> {
            try {
                String username = SecurityContextHolder.getContext().getAuthentication().getName();
                setService.createSet(username, name.getValue());
                Notification.show("Zestaw utworzony");
                getUI().ifPresent(ui -> ui.navigate("sets"));
            } catch (Exception ex) {
                Notification.show(ex.getMessage());
            }
        });

        Button cancel = new Button("Anuluj", e -> getUI().ifPresent(ui -> ui.navigate("")));

        add(name, save, cancel);
    }
}
