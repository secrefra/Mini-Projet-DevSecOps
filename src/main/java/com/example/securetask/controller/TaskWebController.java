package com.example.securetask.controller;

import com.example.securetask.dto.TaskForm;
import com.example.securetask.model.AppUser;
import com.example.securetask.model.Priority;
import com.example.securetask.model.TaskStatus;
import com.example.securetask.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages web de gestion des tâches. Toutes les modifications passent par POST + jeton CSRF. */
@Controller
@RequestMapping("/tasks")
public class TaskWebController {

    private final TaskService taskService;
    private final CurrentUser currentUser;

    public TaskWebController(TaskService taskService, CurrentUser currentUser) {
        this.taskService = taskService;
        this.currentUser = currentUser;
    }

    @ModelAttribute
    public void referenceData(Model model) {
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("statuses", TaskStatus.values());
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails principal, Model model) {
        model.addAttribute("tasks", taskService.listTasks(currentUser.from(principal)));
        return "tasks/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new TaskForm());
        model.addAttribute("taskId", null);
        return "tasks/form";
    }

    @PostMapping
    public String create(@AuthenticationPrincipal UserDetails principal,
                         @Valid @ModelAttribute("form") TaskForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("taskId", null);
            return "tasks/form";
        }
        taskService.createTask(form, currentUser.from(principal));
        redirect.addFlashAttribute("message", "Tâche créée");
        return "redirect:/tasks";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id, Model model) {
        AppUser user = currentUser.from(principal);
        model.addAttribute("form", TaskForm.from(taskService.getTask(id, user)));
        model.addAttribute("taskId", id);
        return "tasks/form";
    }

    @PostMapping("/{id}")
    public String update(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
                         @Valid @ModelAttribute("form") TaskForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("taskId", id);
            return "tasks/form";
        }
        taskService.updateTask(id, form, currentUser.from(principal));
        redirect.addFlashAttribute("message", "Tâche modifiée");
        return "redirect:/tasks";
    }

    @PostMapping("/{id}/complete")
    public String complete(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
                           RedirectAttributes redirect) {
        taskService.completeTask(id, currentUser.from(principal));
        redirect.addFlashAttribute("message", "Tâche terminée");
        return "redirect:/tasks";
    }

    @PostMapping("/{id}/delete")
    public String delete(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
                         RedirectAttributes redirect) {
        taskService.deleteTask(id, currentUser.from(principal));
        redirect.addFlashAttribute("message", "Tâche supprimée");
        return "redirect:/tasks";
    }
}
