package com.example.securetask.controller;

import com.example.securetask.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Page réservée au rôle ADMIN (contrôle fait dans SecurityConfig). */
@Controller
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/admin/users")
    public String users(Model model) {
        model.addAttribute("users", userService.listUsers());
        return "admin/users";
    }
}
