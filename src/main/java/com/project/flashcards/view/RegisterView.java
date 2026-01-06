package com.project.flashcards.view;

import com.project.flashcards.service.UserService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("register")
@PageTitle("Rejestracja")
@AnonymousAllowed
public class RegisterView extends VerticalLayout {

    public RegisterView(UserService userService) {
        setAlignItems(Alignment.CENTER);
        setSpacing(true);

        H2 title = new H2("Załóż konto");

        TextField username = new TextField("Nazwa użytkownika");
        username.setWidth("320px");

        PasswordField password = new PasswordField("Hasło");
        password.setWidth("320px");

        PasswordField password2 = new PasswordField("Powtórz hasło");
        password2.setWidth("320px");

        Span info = new Span();
        info.setVisible(false);

        Button registerBtn = new Button("Utwórz konto");
        registerBtn.setWidth("320px");

        Button backToLogin = new Button("Powrót do logowania",
                e -> getUI().ifPresent(ui -> ui.navigate("login")));

        registerBtn.addClickListener(e -> {
            String u = username.getValue() == null ? "" : username.getValue().trim();
            String p1 = password.getValue() == null ? "" : password.getValue();
            String p2 = password2.getValue() == null ? "" : password2.getValue();

            // prosta walidacja po polsku
            if (u.isBlank()) {
                showError(info, "Podaj nazwę użytkownika.");
                return;
            }
            if (p1.isBlank()) {
                showError(info, "Podaj hasło.");
                return;
            }
            if (p1.length() < 4) {
                showError(info, "Hasło musi mieć co najmniej 4 znaki.");
                return;
            }
            if (!p1.equals(p2)) {
                showError(info, "Hasła nie są takie same.");
                return;
            }

            try {
                userService.register(u, p1);

                Notification.show("Konto utworzone. Możesz się zalogować.", 3000, Notification.Position.TOP_CENTER);
                getUI().ifPresent(ui -> ui.navigate("login"));
            } catch (IllegalArgumentException ex) {
                showError(info, ex.getMessage());
            } catch (Exception ex) {
                showError(info, "Wystąpił błąd podczas rejestracji.");
            }
        });

        HorizontalLayout actions = new HorizontalLayout(backToLogin);
        actions.setJustifyContentMode(JustifyContentMode.CENTER);

        add(title, username, password, password2, registerBtn, info, actions);
    }

    private void showError(Span info, String msg) {
        info.setText(msg);
        info.getStyle().set("color", "red");
        info.setVisible(true);
    }
}
