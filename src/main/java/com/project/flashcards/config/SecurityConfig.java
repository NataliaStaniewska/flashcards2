package com.project.flashcards.config;

import com.project.flashcards.repository.UserRepository;
import com.project.flashcards.view.LoginView;
import com.vaadin.flow.spring.security.VaadinWebSecurity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


// klasa konfiguracyjna, dziedziczy po klasie VaadinWebSecurity która jest gotowa integracją Vaadin + Spring Security
@Configuration
public class SecurityConfig extends VaadinWebSecurity {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
    	// ustawienie domyślnych zabezpieczeń kompatybilych z Vaadinem, żądania vaadin, inegracja z adnotacjami jak premitall
        super.configure(http);
        // ustawienie własnego vaadinowgo widoku dla logowania, zastępuje domyślną stronę generowaną przez springa
        setLoginView(http, LoginView.class);
    }

    // weryfikacja przy logowaniu, szukamy użytkownika w bazie, tworzymy obiekt user details
    @Bean
    public UserDetailsService userDetailsService(UserRepository repo) {
        return username -> repo.findByUsername(username)
                .map(user -> org.springframework.security.core.userdetails.User
                        .withUsername(user.getUsername())
                        .password(user.getPassword())
                        .roles("USER") // narazie nie wykorzystujemy roli, baza pod rozszerzenia
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
    

    // brak kodowania haseł 
    @Bean // "ta metoda tworzy obiekt, którego spring będzie używał w całej aplikacji"
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }
}
