package com.project.flashcards.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.spring.security.AuthenticationContext;

public class MainLayout extends AppLayout implements AfterNavigationObserver {

    private final Button startBtn = new Button("Start");
    private final Button logoutBtn = new Button("Wyloguj");

    public MainLayout(AuthenticationContext authContext) {

        // Tytuł
        Span title = new Span("Fiszki");
        title.getStyle().set("font-weight", "800");
        title.getStyle().set("font-size", "22px");
        title.getStyle().set("letter-spacing", "0.2px");

        // Przyciski
        startBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        startBtn.getStyle().set("border-radius", "999px");
        startBtn.addClickListener(e ->
                getUI().ifPresent(ui -> ui.navigate(""))
        );

        logoutBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        logoutBtn.getStyle().set("border-radius", "999px");
        logoutBtn.addClickListener(e -> authContext.logout());

        HorizontalLayout right = new HorizontalLayout(startBtn, logoutBtn);
        right.setSpacing(true);
        right.setAlignItems(HorizontalLayout.Alignment.CENTER);

        //Pasek
        HorizontalLayout top = new HorizontalLayout(title, right);
        top.setWidthFull();
        top.setAlignItems(HorizontalLayout.Alignment.CENTER);
        top.expand(title);

        // wygląd paska
        top.getStyle().set("padding", "10px 16px");
        top.getStyle().set("border-radius", "14px");
        top.getStyle().set("margin", "10px 12px");
        top.getStyle().set("box-shadow", "0 10px 24px rgba(0,0,0,0.10)");
        top.getStyle().set("background", "var(--lumo-base-color)");

        //ramka
        top.getStyle().set("border", "1px solid var(--lumo-contrast-10pct)");

        addToNavbar(top);
        setPrimarySection(Section.NAVBAR);
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        String path = UI.getCurrent().getInternals().getActiveViewLocation().getPath();
        boolean onHome = (path == null || path.isBlank());

        // na ekranie głównym nie ma start
        startBtn.setVisible(!onHome);
    }
}
