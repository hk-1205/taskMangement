
package com.example.task;

import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class TaskService {

    private final TaskRepository repository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public TaskService(
            TaskRepository repository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional

    public User registerUser(RegisterUserRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("Email is already registered");
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User(
                request.getId(),
                request.getName(),
                email,
                hashedPassword
        );

        userRepository.save(user);

        return user;
    }

    public User getUserById(int id) {
        User user = userRepository.findById(id);

        if (user == null) {
            throw new IllegalArgumentException(
                    "User not found with ID: " + id);
        }

        return user;
    }

    @Transactional
    public void addTask(Task task) {
        repository.save(task);
    }

    @Transactional
    public Task createTask(int id, String title, int userId) {
        User user = getUserById(userId);

        Task task = new Task(id, title, user);

        repository.save(task);

        return task;
    }

    public Task getTaskById(int id) {
        Task task = repository.findById(id);

        if (task == null) {
            throw new TaskNotFoundException(
                    "Task not found with ID: " + id);
        }

        return task;
    }

    public List<Task> getIncompleteTasks() {
        return repository.findIncompleteTasks();
    }

    public List<Task> getCompletedTasks() {
        return repository.findCompletedTasks();
    }

    public List<Task> getAllTasks() {
        return repository.findAll();
    }

    public Page<Task> getAllTasks(Pageable pageable) {
        return repository.getAllTasks(pageable);
    }

    public List<Task> searchTasksByTitle(String keyword) {
        return repository.findByTitleContaining(keyword);
    }

    public List<Task> searchTasksStartingWith(String keyword) {
        return repository.findByTitleStartingWith(keyword);
    }

    public List<Task> searchTasksUsingQuery(String keyword) {
        return repository.searchByTitle(keyword);
    }

    @Transactional
    public void deleteTask(int id) {
        Task task = repository.findById(id);

        if (task == null) {
            throw new TaskNotFoundException(
                    "Task not found with ID: " + id);
        }

        repository.deleteById(id);
    }

    public List<Task> filterTasks(String keyword, Boolean completed) {

        Specification<Task> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.conjunction();

        if (keyword != null && !keyword.isBlank()) {
            specification = specification.and(
                    TaskSpecifications.hasTitle(keyword)
            );
        }

        if (completed != null) {
            specification = specification.and(
                    TaskSpecifications.isCompleted(completed)
            );
        }

        return repository.filterTasks(specification);
    }

    @Transactional
    public Task updateTaskTitle(int id, String newTitle) {
        Task task = repository.findById(id);

        if (task == null) {
            throw new TaskNotFoundException(
                    "Task not found with ID: " + id);
        }

        task.updateTitle(newTitle);
        repository.save(task);

        return task;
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


