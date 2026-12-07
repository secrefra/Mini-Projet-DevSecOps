package com.example.securetask.dto;

import com.example.securetask.model.Role;
import java.time.Instant;

/** Vue administrateur d'un compte : jamais de mot de passe, même haché. */
public record UserSummary(Long id, String username, Role role, Instant createdAt, long taskCount) {
}
