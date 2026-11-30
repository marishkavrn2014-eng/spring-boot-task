package com.example.task;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

import javax.sql.DataSource;

/** JDBC user store that reports blocked users as locked accounts. */
public class BlockingJdbcUserDetailsManager extends JdbcUserDetailsManager {

    private final LoginAttemptService attempts;

    public BlockingJdbcUserDetailsManager(DataSource dataSource, LoginAttemptService attempts) {
        super(dataSource);
        this.attempts = attempts;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDetails user = super.loadUserByUsername(username);
        if (attempts.isBlocked(user.getUsername())) {
            return User.withUserDetails(user).accountLocked(true).build();
        }
        return user;
    }
}

