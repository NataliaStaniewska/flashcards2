package com.project.flashcards.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.Locale;
import java.util.Map;

@Route("login")
@PageTitle("Logowanie")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final Span error = new Span();

    public LoginView() {
        setAlignItems(Alignment.CENTER);
        setSpacing(true);

        getUI().ifPresent(ui -> ui.setLocale(new Locale("pl", "PL")));

        H2 title = new H2("Zaloguj się");

        TextField username = new TextField("Nazwa użytkownika");
        username.setWidth("320px");

        PasswordField password = new PasswordField("Hasło");
        password.setWidth("320px");

        Button loginBtn = new Button("Zaloguj się");
        loginBtn.setWidth("320px");

        Button registerBtn = new Button("Załóż konto", e ->
                getUI().ifPresent(ui -> ui.navigate("register"))
        );

        error.getStyle().set("color", "red");
        error.setVisible(false);

        loginBtn.addClickListener(e -> {
            String u = username.getValue() == null ? "" : username.getValue().trim();
            String p = password.getValue() == null ? "" : password.getValue();

            if (u.isBlank() || p.isBlank()) {
                error.setText("Podaj nazwę użytkownika i hasło.");
                error.setVisible(true);
                return;
            }

            String ctx = VaadinService.getCurrentRequest().getContextPath();
            getElement().executeJs(
                    """
                    const form = document.createElement('form');
                    form.method = 'POST';
                    form.action = $0 + '/login';
                    form.style.display = 'none';

                    const u = document.createElement('input');
                    u.name = 'username';
                    u.value = $1;
                    form.appendChild(u);

                    const p = document.createElement('input');
                    p.name = 'password';
                    p.value = $2;
                    form.appendChild(p);

                    document.body.appendChild(form);
                    form.submit();
                    """,
                    ctx, u, p
            );
        });

        HorizontalLayout actions = new HorizontalLayout(registerBtn);
        actions.setJustifyContentMode(JustifyContentMode.CENTER);

        add(title, username, password, loginBtn, error, actions);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Map<String, java.util.List<String>> params =
                event.getLocation().getQueryParameters().getParameters();

        if (params.containsKey("error")) {
            error.setText("Nieprawidłowa nazwa użytkownika lub hasło.");
            error.setVisible(true);
        }
    }
}
 