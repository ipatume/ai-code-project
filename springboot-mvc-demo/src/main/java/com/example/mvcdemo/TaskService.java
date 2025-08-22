package com.example.mvcdemo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    public List<Task> findAll() {
        return repo.findAll();
    }

    public Task findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
    }

    public Task create(Task t) {
        t.setId(null);
        return repo.save(t);
    }

    public Task update(Long id, Task updated) {
        Task t = findById(id);
        t.setTitle(updated.getTitle());
        t.setDescription(updated.getDescription());
        t.setDueDate(updated.getDueDate());
        t.setImportant(updated.isImportant());
        t.setStatus(updated.getStatus());
        return repo.save(t);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
