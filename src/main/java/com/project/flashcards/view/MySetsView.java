package com.project.flashcards.view;

import com.project.flashcards.model.FlashcardSet;
import com.project.flashcards.service.FlashcardSetService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Route("sets")
@PageTitle("Moje zestawy")
@PermitAll
public class MySetsView extends VerticalLayout {

    private final FlashcardSetService setService;
    private final Grid<FlashcardSet> grid = new Grid<>(FlashcardSet.class, false);

    public MySetsView(FlashcardSetService setService) {
        this.setService = setService;

        add(new H2("Moje zestawy"));

        grid.addColumn(FlashcardSet::getName)
                .setHeader("Nazwa")
                .setAutoWidth(true);

        grid.addComponentColumn(set -> {

            Button open = new Button("Fiszki", e ->
                    getUI().ifPresent(ui -> ui.navigate("sets/" + set.getId()))
            );

            Button study = new Button("Ucz się", e ->
                    getUI().ifPresent(ui -> ui.navigate("sets/" + set.getId() + "/study"))
            );

            Button delete = new Button("Usuń", e -> {
                try {
                    setService.deleteSet(getUsername(), set.getId());
                    Notification.show("Usunięto zestaw");
                    refresh();
                } catch (Exception ex) {
                    Notification.show(ex.getMessage());
                }
            });

            return new HorizontalLayout(open, study, delete);

        }).setHeader("Akcje");



        add(grid);

        refresh();
    }

    private void refresh() {
        List<FlashcardSet> sets = setService.getMySets(getUsername());
        grid.setItems(sets);
    }

    private String getUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
