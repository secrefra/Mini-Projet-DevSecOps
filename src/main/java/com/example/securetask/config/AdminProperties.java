package com.example.securetask.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Identifiants de l'administrateur initial, lus depuis les variables
 * d'environnement ADMIN_USERNAME et ADMIN_PASSWORD. Jamais écrits dans le code.
 */
@ConfigurationProperties(prefix = "app.admin")
public record AdminProperties(String username, String password) {
}
