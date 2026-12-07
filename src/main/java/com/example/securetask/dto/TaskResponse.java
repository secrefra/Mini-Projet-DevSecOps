package com.example.securetask.dto;

import com.example.securetask.model.Priority;
import com.example.securetask.model.Task;
import com.example.securetask.model.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Représentation JSON d'une tâche. On n'expose jamais l'entité JPA directement
 * (pas de fuite du propriétaire ni de son mot de passe haché).
 */
public record TaskResponse(
        Long id,
        String title,
        String description,
        Priority priority,
        TaskStatus status,
        LocalDate dueDate,
        Instant createdAt,
        Instant updatedAt) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.getStatus(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt());
    }
}
