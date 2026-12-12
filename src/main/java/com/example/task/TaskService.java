
package com.example.task;

import java.util.List;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
@Service
public class TaskService {

    private final TaskRepository repository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }
    public void addUser(User user) {
        userRepository.save(user);
    }
    public User getUserById(int id) {
        User user = userRepository.findById(id);

        if (user == null) {
            throw new IllegalArgumentException("User not found with ID: " + id);
        }

        return user;
    }
    public void addTask(Task task) {

        repository.save(task);
    }

    public Task createTask(int id, String title, int userId) {
        User user = getUserById(userId);

        Task task = new Task(id, title, user);

        repository.save(task);

        return task;
    }


    public Task getTaskById(int id) {
        Task task = repository.findById(id);

        if (task == null) {
            throw new TaskNotFoundException("Task not found with ID: " + id);
        }

        return task;
    }
    public List<Task> getIncompleteTasks() {
        return repository.findIncompleteTasks();
    }

    public List<Task> getAllTasks() {
        return repository.findAll();
    }

    public void deleteTask(int id) {
        Task task = repository.findById(id);

        if (task == null) {
            throw new TaskNotFoundException("Task not found with ID: " + id);
        }

        repository.deleteById(id);
    }
    @PostConstruct
    public void initialize() {
        System.out.println("TaskService Bean initialized!");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("TaskService Bean is being destroyed!");
    }
}

