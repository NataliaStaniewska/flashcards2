package com.project.flashcards.view;

import com.project.flashcards.model.FlashcardSet;
import com.project.flashcards.service.FlashcardSetService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

@Route(value = "sets", layout = MainLayout.class)
@PageTitle("Moje zestawy")
@PermitAll
public class MySetsView extends VerticalLayout {

    private final FlashcardSetService setService;
    private final Grid<FlashcardSet> grid = new Grid<>(FlashcardSet.class, false);

    public MySetsView(FlashcardSetService setService) {
        this.setService = setService;

        // strona
        addClassName("page");
        setWidthFull();
        setAlignItems(Alignment.CENTER);

        // karta
        VerticalLayout card = new VerticalLayout();
        card.addClassName("card");
        card.setWidthFull();
        card.setMaxWidth("1100px");
        card.setSpacing(true);


        H2 title = new H2("Moje zestawy");
        title.getStyle().set("margin", "0");

        Button backBtn = new Button("Powrót", e ->
                getUI().ifPresent(ui -> ui.navigate(""))
        );
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout header = new HorizontalLayout(title, backBtn);
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.expand(title);



        // grid
        grid.addColumn(FlashcardSet::getName)
                .setHeader("Nazwa")
                .setFlexGrow(1);

        grid.addComponentColumn(set -> {
            Button cardsBtn = new Button("Fiszki", e ->
                    getUI().ifPresent(ui -> ui.navigate("sets/" + set.getId()))
            );

            Button studyBtn = new Button("Ucz się");
            studyBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            studyBtn.addClickListener(e -> openStudyDialog(set.getId()));

            Button editBtn = new Button("Zmień nazwę", e ->
                    getUI().ifPresent(ui -> ui.navigate("sets/" + set.getId() + "/edit"))
            );

            Button deleteBtn = new Button("Usuń", e -> {
                try {
                    setService.deleteSet(getUsername(), set.getId());
                    Notification.show("Usunięto zestaw");
                    refresh();
                } catch (Exception ex) {
                    Notification.show(ex.getMessage());
                }
            });
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

            HorizontalLayout actions = new HorizontalLayout(cardsBtn, studyBtn, editBtn, deleteBtn);
            actions.setSpacing(true);
            return actions;
        }).setHeader("Akcje").setAutoWidth(true);

        grid.setWidthFull();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_COLUMN_BORDERS);
        
		        Button addBtn = new Button("Utwórz zestaw", e ->
		        getUI().ifPresent(ui -> ui.navigate("sets/new"))
		);
		addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
		
		HorizontalLayout footer = new HorizontalLayout(addBtn);
		footer.setWidthFull();
		footer.setJustifyContentMode(JustifyContentMode.END);



        card.add(header, grid, footer);
        add(card);

        refresh();
    }

    private void openStudyDialog(Long setId) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Wybierz tryb nauki");

        Button flashcardsBtn = new Button("Fiszki", e -> {
            dialog.close();
            getUI().ifPresent(ui -> ui.navigate("sets/" + setId + "/study/flashcards"));
        });
        flashcardsBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button testBtn = new Button("Test", e -> {
            dialog.close();
            getUI().ifPresent(ui -> ui.navigate("sets/" + setId + "/study/test"));
        });

        Button cancelBtn = new Button("Anuluj", e -> dialog.close());
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout buttons = new HorizontalLayout(flashcardsBtn, testBtn, cancelBtn);
        buttons.setSpacing(true);

        VerticalLayout content = new VerticalLayout(buttons);
        content.setSpacing(true);
        content.setPadding(false);

        dialog.add(content);
        dialog.open();
    }

    private void refresh() {
        grid.setItems(setService.getMySets(getUsername()));
    }

    private String getUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
