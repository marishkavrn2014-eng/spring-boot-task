package com.example.task;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /** Logout confirmation page; the button submits POST /logout. */
    @GetMapping("/logout")
    public String logout() {
        return "logout";
    }

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("email", authentication.getName());
        model.addAttribute("authorities", authentication.getAuthorities());
        return "home";
    }
}

