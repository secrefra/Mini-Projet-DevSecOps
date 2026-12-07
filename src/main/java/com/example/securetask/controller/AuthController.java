package com.example.securetask.controller;

import com.example.securetask.dto.RegistrationForm;
import com.example.securetask.exception.UsernameAlreadyUsedException;
import com.example.securetask.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult result) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            userService.register(form);
        } catch (UsernameAlreadyUsedException e) {
            result.rejectValue("username", "duplicate", e.getMessage());
            return "register";
        }
        return "redirect:/login?registered";
    }
}
