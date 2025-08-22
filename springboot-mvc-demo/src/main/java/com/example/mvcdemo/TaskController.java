package com.example.mvcdemo;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @PreAuthorize("hasAuthority('TASK_READ')")
    @GetMapping
    public String index(Model model) {
        model.addAttribute("tasks", service.findAll());
        return "tasks/index";
    }

    @PreAuthorize("hasAuthority('TASK_WRITE')")
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("task", new Task());
        model.addAttribute("statuses", Task.Status.values());
        return "tasks/form";
    }

    @PreAuthorize("hasAuthority('TASK_WRITE')")
    @PostMapping
    public String create(@Valid @ModelAttribute("task") Task task,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", Task.Status.values());
            return "tasks/form";
        }
        service.create(task);
        return "redirect:/tasks";
    }

    @PreAuthorize("hasAuthority('TASK_READ')")
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("task", service.findById(id));
        model.addAttribute("statuses", Task.Status.values());
        return "tasks/form";
    }

    @PreAuthorize("hasAuthority('TASK_WRITE')")
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("task") Task task,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", Task.Status.values());
            return "tasks/form";
        }
        service.update(id, task);
        return "redirect:/tasks";
    }

    @PreAuthorize("hasAuthority('TASK_WRITE')")
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/tasks";
    }
}
