package com.example.task;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

/** Seeds demo users with different permission combinations (passwords stored as BCrypt hashes). */
@Configuration
public class DataInitializer {

    @Bean
    ApplicationRunner seedUsers(JdbcUserDetailsManager manager, PasswordEncoder encoder) {
        return args -> {
            create(manager, encoder, "info@example.com", "info123", SecurityConfig.VIEW_INFO);
            create(manager, encoder, "admin@example.com", "admin123", SecurityConfig.VIEW_ADMIN);
            create(manager, encoder, "both@example.com", "both123",
                    SecurityConfig.VIEW_INFO, SecurityConfig.VIEW_ADMIN);
        };
    }

    private void create(JdbcUserDetailsManager manager, PasswordEncoder encoder,
                        String email, String password, String... authorities) {
        if (!manager.userExists(email)) {
            manager.createUser(User.withUsername(email)
                    .password(encoder.encode(password))
                    .authorities(authorities)
                    .build());
        }
    }
}

