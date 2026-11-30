package com.example.task;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

@Configuration
public class SecurityConfig {

    public static final String VIEW_INFO = "VIEW_INFO";
    public static final String VIEW_ADMIN = "VIEW_ADMIN";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/about", "/login", "/css/**").permitAll()
                        .requestMatchers("/info").hasAuthority(VIEW_INFO)
                        .requestMatchers("/admin", "/blocked-users").hasAuthority(VIEW_ADMIN)
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", false)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    /** BCrypt: random salt per password, embedded in the stored hash. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Users are stored in the database; email is used as the username. */
    @Bean
    BlockingJdbcUserDetailsManager userDetailsService(DataSource dataSource, LoginAttemptService attempts) {
        return new BlockingJdbcUserDetailsManager(dataSource, attempts);
    }
}

