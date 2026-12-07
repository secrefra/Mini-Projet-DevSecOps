package com.example.securetask.dto;

import com.example.securetask.model.Priority;
import com.example.securetask.model.Task;
import com.example.securetask.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Objet d'échange pour créer ou modifier une tâche (formulaire web et API JSON).
 * Il ne contient ni l'identifiant ni le propriétaire : un client ne peut donc
 * pas les imposer (protection contre l'affectation de masse).
 */
public class TaskForm {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 100, message = "Le titre ne doit pas dépasser 100 caractères")
    private String title;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    @NotNull(message = "La priorité est obligatoire")
    private Priority priority = Priority.MEDIUM;

    @NotNull(message = "Le statut est obligatoire")
    private TaskStatus status = TaskStatus.TODO;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate;

    public static TaskForm from(Task task) {
        TaskForm form = new TaskForm();
        form.setTitle(task.getTitle());
        form.setDescription(task.getDescription());
        form.setPriority(task.getPriority());
        form.setStatus(task.getStatus());
        form.setDueDate(task.getDueDate());
        return form;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}
