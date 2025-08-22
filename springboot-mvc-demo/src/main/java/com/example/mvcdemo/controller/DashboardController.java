package com.example.mvcdemo.controller;

import com.example.mvcdemo.model.Permission;
import com.example.mvcdemo.repo.AppUserRepository;
import com.example.mvcdemo.TaskRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final AppUserRepository users;
    private final TaskRepository tasks;

    public DashboardController(AppUserRepository users, TaskRepository tasks) {
        this.users = users;
        this.tasks = tasks;
    }

    @PreAuthorize("hasAuthority('DASHBOARD_VIEW')")
    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("userCount", users.count());
        model.addAttribute("taskCount", tasks.count());
        return "dashboard";
    }
}
