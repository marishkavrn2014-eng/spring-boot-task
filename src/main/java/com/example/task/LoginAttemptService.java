package com.example.task;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/** Brute force protector: blocks an email after too many failed logins. */
@Service
public class LoginAttemptService {

    private final int maxAttempts;
    private final Duration blockDuration;

    private final Map<String, Integer> failures = new ConcurrentHashMap<>();
    private final Map<String, Instant> blockedUntil = new ConcurrentHashMap<>();

    public LoginAttemptService(
            @Value("${app.security.bruteforce.max-attempts:3}") int maxAttempts,
            @Value("${app.security.bruteforce.block-minutes:5}") long blockMinutes) {
        this.maxAttempts = maxAttempts;
        this.blockDuration = Duration.ofMinutes(blockMinutes);
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        String email = event.getAuthentication().getName();
        if (isBlocked(email)) {
            return;
        }
        int count = failures.merge(email, 1, Integer::sum);
        if (count >= maxAttempts) {
            failures.remove(email);
            blockedUntil.put(email, Instant.now().plus(blockDuration));
        }
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        failures.remove(event.getAuthentication().getName());
    }

    public boolean isBlocked(String email) {
        Instant until = blockedUntil.get(email);
        if (until == null) {
            return false;
        }
        if (until.isAfter(Instant.now())) {
            return true;
        }
        blockedUntil.remove(email);
        return false;
    }

    /** Currently blocked emails with the time the block ends. */
    public Map<String, Instant> blockedUsers() {
        Instant now = Instant.now();
        blockedUntil.values().removeIf(until -> !until.isAfter(now));
        return blockedUntil.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}

