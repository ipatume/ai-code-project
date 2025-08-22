package com.example.mvcdemo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import com.example.mvcdemo.model.*;
import com.example.mvcdemo.repo.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner init(TaskRepository repo, AppUserRepository users, PasswordEncoder encoder) {
        return args -> {
            if (users.count() == 0) {
                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setEmail("admin@example.com");
                admin.setRole(Role.ADMIN);
                admin.setPasswordHash(encoder.encode("admin123"));
                users.save(admin);

                AppUser user = new AppUser();
                user.setUsername("user");
                user.setEmail("user@example.com");
                user.setRole(Role.USER);
                user.setPasswordHash(encoder.encode("user123"));
                users.save(user);
            }

            if (repo.count() == 0) {
                repo.save(new Task("Design database schema", "Draft ERD and relationships", LocalDate.now().plusDays(3), true, Task.Status.IN_PROGRESS));
                repo.save(new Task("Implement login", "Add email/password auth", LocalDate.now().plusDays(7), false, Task.Status.TODO));
                repo.save(new Task("Write unit tests", "Cover service layer", LocalDate.now().plusDays(10), false, Task.Status.TODO));
            }
        };
    }
}
