package com.example.task;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import javax.sql.DataSource;
@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/about").permitAll()
                        .anyRequest().authenticated())
                .formLogin(Customizer.withDefaults())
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
    JdbcUserDetailsManager userDetailsService(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }
    /** Creates the initial user if it does not exist yet. */
    @Bean
    ApplicationRunner initUser(
            JdbcUserDetailsManager manager,
            PasswordEncoder encoder,
            @Value("${app.security.user.email}") String email,
            @Value("${app.security.user.password}") String password) {
        return args -> {
            if (!manager.userExists(email)) {
                manager.createUser(User.withUsername(email)
                        .password(encoder.encode(password))
                        .roles("USER")
                        .build());
            }
        };
    }
}
