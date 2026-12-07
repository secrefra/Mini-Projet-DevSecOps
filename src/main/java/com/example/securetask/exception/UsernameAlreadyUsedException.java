package com.example.securetask.exception;

public class UsernameAlreadyUsedException extends RuntimeException {

    public UsernameAlreadyUsedException() {
        super("Ce nom d'utilisateur est déjà utilisé");
    }
}
