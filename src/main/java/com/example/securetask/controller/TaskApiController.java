package com.example.securetask.controller;

import com.example.securetask.dto.TaskForm;
import com.example.securetask.dto.TaskResponse;
import com.example.securetask.model.Task;
import com.example.securetask.service.TaskService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST JSON. Authentification HTTP Basic (voir SecurityConfig). */
@RestController
@RequestMapping("/api/tasks")
public class TaskApiController {

    private final TaskService taskService;
    private final CurrentUser currentUser;

    public TaskApiController(TaskService taskService, CurrentUser currentUser) {
        this.taskService = taskService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<TaskResponse> list(@AuthenticationPrincipal UserDetails principal) {
        return taskService.listTasks(currentUser.from(principal)).stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/{id}")
    public TaskResponse get(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id) {
        return TaskResponse.from(taskService.getTask(id, currentUser.from(principal)));
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@AuthenticationPrincipal UserDetails principal,
                                               @Valid @RequestBody TaskForm form) {
        Task task = taskService.createTask(form, currentUser.from(principal));
        return ResponseEntity.created(URI.create("/api/tasks/" + task.getId())).body(TaskResponse.from(task));
    }

    @PutMapping("/{id}")
    public TaskResponse update(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
                               @Valid @RequestBody TaskForm form) {
        return TaskResponse.from(taskService.updateTask(id, form, currentUser.from(principal)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id) {
        taskService.deleteTask(id, currentUser.from(principal));
        return ResponseEntity.noContent().build();
    }
}
