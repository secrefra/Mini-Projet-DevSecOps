package com.example.securetask.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Données saisies à l'inscription. Les règles de validation sont appliquées
 * côté serveur, quelles que soient les vérifications faites par le navigateur.
 */
public class RegistrationForm {

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Pattern(regexp = "^[a-zA-Z0-9_.-]{3,30}$",
            message = "3 à 30 caractères : lettres, chiffres, point, tiret ou souligné")
    private String username;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 12, max = 128, message = "Le mot de passe doit contenir entre 12 et 128 caractères")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).*$",
            message = "Le mot de passe doit contenir une minuscule, une majuscule et un chiffre")
    private String password;

    @NotBlank(message = "La confirmation est obligatoire")
    private String confirmPassword;

    @AssertTrue(message = "Les deux mots de passe ne correspondent pas")
    public boolean isPasswordConfirmed() {
        return password != null && password.equals(confirmPassword);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
