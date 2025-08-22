package com.example.mvcdemo.controller;

import com.example.mvcdemo.model.AppUser;
import com.example.mvcdemo.model.Role;
import com.example.mvcdemo.repo.AppUserRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasAuthority('USER_MANAGE')")
public class UserAdminController {

    private final AppUserRepository repo;
    private final PasswordEncoder encoder;

    public UserAdminController(AppUserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", repo.findAll());
        model.addAttribute("roles", Role.values());
        return "users/index";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("u", new AppUser());
        model.addAttribute("roles", Role.values());
        return "users/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("u") AppUser u, BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("roles", Role.values());
            return "users/form";
        }
        u.setPasswordHash(encoder.encode(u.getPasswordHash()));
        u.setFailedLoginCount(0);
        u.setLocked(false);
        repo.save(u);
        return "redirect:/admin/users";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("u", repo.findById(id).orElseThrow());
        model.addAttribute("roles", Role.values());
        return "users/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("u") AppUser u, BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("roles", Role.values());
            return "users/form";
        }
        AppUser current = repo.findById(id).orElseThrow();
        current.setEmail(u.getEmail());
        current.setUsername(u.getUsername());
        current.setRole(u.getRole());
        current.setEnabled(u.isEnabled());
        // update password if looks like not hashed (naive check)
        if (u.getPasswordHash() != null && u.getPasswordHash().length() < 60) {
            current.setPasswordHash(encoder.encode(u.getPasswordHash()));
        }
        repo.save(current);
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        repo.deleteById(id);
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/unlock")
    public String unlock(@PathVariable Long id) {
        AppUser u = repo.findById(id).orElseThrow();
        u.setLocked(false);
        u.setFailedLoginCount(0);
        repo.save(u);
        return "redirect:/admin/users";
    }
}
