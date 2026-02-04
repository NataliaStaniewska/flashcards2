package com.project.flashcards.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@PermitAll
@Route(value = "", layout = MainLayout.class)
@PageTitle("Start")
public class MainView extends VerticalLayout {

    public MainView() {

        // pobranie nazwy użytkownika
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        // ustawienia strony
        addClassName("page");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        // karta
        VerticalLayout card = new VerticalLayout();
        card.addClassName("card");
        card.setWidthFull();
        card.setMaxWidth("800px");
        card.setAlignItems(Alignment.CENTER);
        card.setSpacing(true);

        H1 welcome = new H1("Witaj, " + username + "!");
        welcome.getStyle().set("margin", "0");

        Paragraph subtitle = new Paragraph("Wybierz, co chcesz zrobić:");
        subtitle.getStyle().set("margin", "0");
        subtitle.getStyle().set("opacity", "0.8");

        Button sets = new Button("Moje zestawy", e ->
                getUI().ifPresent(ui -> ui.navigate("sets"))
        );
        sets.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);

        Button newSet = new Button("Utwórz zestaw", e ->
                getUI().ifPresent(ui -> ui.navigate("sets/new"))
        );
        newSet.addThemeVariants(ButtonVariant.LUMO_LARGE);

        HorizontalLayout actions = new HorizontalLayout(sets, newSet);
        actions.setSpacing(true);
        actions.setJustifyContentMode(JustifyContentMode.CENTER);

        card.add(welcome, subtitle, actions);
        add(card);
    }
}
