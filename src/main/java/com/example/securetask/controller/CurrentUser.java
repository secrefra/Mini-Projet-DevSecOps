package com.example.securetask.controller;

import com.example.securetask.model.AppUser;
import com.example.securetask.service.UserService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/** Retrouve l'entité de l'utilisateur authentifié à partir de Spring Security. */
@Component
public class CurrentUser {

    private final UserService userService;

    public CurrentUser(UserService userService) {
        this.userService = userService;
    }

    public AppUser from(UserDetails principal) {
        return userService.getByUsername(principal.getUsername());
    }
}
