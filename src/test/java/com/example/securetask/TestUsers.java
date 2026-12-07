package com.example.securetask;

import com.example.securetask.dto.RegistrationForm;

/** Aide aux tests : fabrique un formulaire d'inscription valide. */
public final class TestUsers {

    public static final String PASSWORD = "Str0ngPassword!";

    private TestUsers() {
    }

    public static RegistrationForm form(String username) {
        RegistrationForm form = new RegistrationForm();
        form.setUsername(username);
        form.setPassword(PASSWORD);
        form.setConfirmPassword(PASSWORD);
        return form;
    }
}
