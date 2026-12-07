package com.example.securetask;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.securetask.dto.TaskForm;
import com.example.securetask.exception.TaskNotFoundException;
import com.example.securetask.metrics.SecurityMetrics;
import com.example.securetask.model.AppUser;
import com.example.securetask.model.Priority;
import com.example.securetask.model.Role;
import com.example.securetask.model.Task;
import com.example.securetask.model.TaskStatus;
import com.example.securetask.repository.TaskRepository;
import com.example.securetask.service.TaskService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Tests unitaires de la logique métier, sans base de données (dépendances simulées). */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private SecurityMetrics metrics;

    private TaskService taskService;
    private AppUser alice;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(taskRepository, metrics);
        alice = new AppUser("alice", "hash", Role.USER);
    }

    @Test
    void createTask_trimsInputAndCountsMetric() {
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        TaskForm form = new TaskForm();
        form.setTitle("  Préparer la démo  ");
        form.setDescription("   ");
        form.setPriority(Priority.HIGH);
        form.setStatus(TaskStatus.TODO);

        Task task = taskService.createTask(form, alice);

        assertThat(task.getTitle()).isEqualTo("Préparer la démo");
        assertThat(task.getDescription()).isNull();
        assertThat(task.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(task.getOwner()).isSameAs(alice);
        verify(metrics).taskCreated();
    }

    @Test
    void getTask_ofAnotherUser_isNotFound() {
        // Le dépôt ne trouve rien pour (id, alice) : la tâche 42 appartient à quelqu'un d'autre.
        when(taskRepository.findByIdAndOwner(42L, alice)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTask(42L, alice)).isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void deleteTask_ofAnotherUser_deletesNothing() {
        when(taskRepository.findByIdAndOwner(7L, alice)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.deleteTask(7L, alice)).isInstanceOf(TaskNotFoundException.class);
        verify(taskRepository, never()).delete(any(Task.class));
    }

    @Test
    void completeTask_setsStatusDone() {
        Task task = new Task(alice);
        when(taskRepository.findByIdAndOwner(1L, alice)).thenReturn(Optional.of(task));

        taskService.completeTask(1L, alice);

        assertThat(task.getStatus()).isEqualTo(TaskStatus.DONE);
    }
}
