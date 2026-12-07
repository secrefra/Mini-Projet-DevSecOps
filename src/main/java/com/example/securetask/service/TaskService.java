package com.example.securetask.service;

import com.example.securetask.dto.TaskForm;
import com.example.securetask.exception.TaskNotFoundException;
import com.example.securetask.metrics.SecurityMetrics;
import com.example.securetask.model.AppUser;
import com.example.securetask.model.Task;
import com.example.securetask.repository.TaskRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logique métier des tâches. Chaque méthode reçoit l'utilisateur connecté et
 * ne travaille que sur SES tâches : le contrôle d'accès est fait ici, dans la
 * couche service, et pas seulement dans l'interface.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final SecurityMetrics metrics;

    public TaskService(TaskRepository taskRepository, SecurityMetrics metrics) {
        this.taskRepository = taskRepository;
        this.metrics = metrics;
    }

    @Transactional(readOnly = true)
    public List<Task> listTasks(AppUser owner) {
        return taskRepository.findByOwnerOrderByCreatedAtDesc(owner);
    }

    @Transactional(readOnly = true)
    public Task getTask(Long id, AppUser owner) {
        return taskRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Transactional
    public Task createTask(TaskForm form, AppUser owner) {
        Task task = new Task(owner);
        apply(task, form);
        Task saved = taskRepository.save(task);
        metrics.taskCreated();
        return saved;
    }

    @Transactional
    public Task updateTask(Long id, TaskForm form, AppUser owner) {
        Task task = getTask(id, owner);
        apply(task, form);
        return task;
    }

    @Transactional
    public Task completeTask(Long id, AppUser owner) {
        Task task = getTask(id, owner);
        task.markDone();
        return task;
    }

    @Transactional
    public void deleteTask(Long id, AppUser owner) {
        taskRepository.delete(getTask(id, owner));
    }

    private static void apply(Task task, TaskForm form) {
        String description = form.getDescription() == null || form.getDescription().isBlank()
                ? null
                : form.getDescription().trim();
        task.update(form.getTitle().trim(), description, form.getPriority(), form.getStatus(), form.getDueDate());
    }
}
