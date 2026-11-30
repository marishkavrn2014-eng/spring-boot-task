package com.example.task;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
public class AdminController {

    private final LoginAttemptService attempts;

    public AdminController(LoginAttemptService attempts) {
        this.attempts = attempts;
    }

    @GetMapping("/admin")
    public String admin() {
        return "Admin area";
    }

    /** Blocked emails mapped to the moment the block ends. */
    @GetMapping("/blocked-users")
    public Map<String, Instant> blockedUsers() {
        return attempts.blockedUsers();
    }
}

