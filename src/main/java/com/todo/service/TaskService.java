package com.todo.service;

import com.todo.model.Task;
import com.todo.model.Task.Priority;
import com.todo.model.Task.Status;
import com.todo.repository.TaskRepository;

import java.util.List;
import java.util.Optional;

public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task addTask(String title, String description, Priority priority) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        Task task = new Task(title.trim(), description, priority);
        return repository.create(task);
    }

    public List<Task> getAllTasks() {
        return repository.findAll();
    }

    public Optional<Task> getTaskById(int id) {
        return repository.findById(id);
    }

    public List<Task> getTasksByStatus(Status status) {
        return repository.findByStatus(status);
    }

    public List<Task> getTasksByPriority(Priority priority) {
        return repository.findByPriority(priority);
    }

    public boolean updateTask(int id, String title, String description, Priority priority, Status status) {
        Optional<Task> opt = repository.findById(id);
        if (opt.isEmpty()) return false;

        Task task = opt.get();
        if (title != null && !title.isBlank()) task.setTitle(title.trim());
        if (description != null) task.setDescription(description);
        if (priority != null) task.setPriority(priority);
        if (status != null) task.setStatus(status);

        return repository.update(task);
    }

    public boolean markDone(int id) {
        return repository.updateStatus(id, Status.DONE);
    }

    public boolean markInProgress(int id) {
        return repository.updateStatus(id, Status.IN_PROGRESS);
    }

    public boolean deleteTask(int id) {
        return repository.delete(id);
    }

    public void printStats() {
        int pending    = repository.countByStatus(Status.PENDING);
        int inProgress = repository.countByStatus(Status.IN_PROGRESS);
        int done       = repository.countByStatus(Status.DONE);
        System.out.printf("  Ожидают: %d  |  В работе: %d  |  Готово: %d%n",
                pending, inProgress, done);
    }
}
