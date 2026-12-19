
package com.example.task;

import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;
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

    public int getUserIdByEmail(String email) {
        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new IllegalArgumentException(
                    "Authenticated user not found");
        }

        return user.getId();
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

    public Task getTaskByIdAndUserId(int taskId, int userId) {

        Task task = repository.findByIdAndUserId(taskId, userId);

        if (task == null) {
            throw new TaskNotFoundException(
                    "Task not found for this user with ID: " + taskId);
        }

        return task;
    }

    // Return only tasks owned by this user
    public List<Task> getTasksByUserId(int userId) {
        return repository.findAll()
                .stream()
                .filter(task -> task.getUser() != null
                        && task.getUser().getId() == userId)
                .toList();
    }

    // User-specific pagination
    public Page<Task> getTasksByUserId(int userId, Pageable pageable) {

        List<Task> userTasks = getTasksByUserId(userId);

        int start = (int) pageable.getOffset();

        if (start >= userTasks.size()) {
            return new PageImpl<>(List.of(), pageable, userTasks.size());
        }

        int end = Math.min(start + pageable.getPageSize(), userTasks.size());

        return new PageImpl<>(
                userTasks.subList(start, end),
                pageable,
                userTasks.size()
        );
    }

    public List<Task> getIncompleteTasksForUser(int userId) {
        return getTasksByUserId(userId)
                .stream()
                .filter(task -> !task.isCompleted())
                .toList();
    }

    public List<Task> getCompletedTasksForUser(int userId) {
        return getTasksByUserId(userId)
                .stream()
                .filter(Task::isCompleted)
                .toList();
    }

    public List<Task> searchTasksByUserId(int userId, String keyword) {
        return getTasksByUserId(userId)
                .stream()
                .filter(task -> task.getTitle()
                        .contains(keyword))
                .toList();
    }

    public List<Task> searchTasksStartingWithUserId(
            int userId, String keyword) {

        return getTasksByUserId(userId)
                .stream()
                .filter(task -> task.getTitle()
                        .startsWith(keyword))
                .toList();
    }

    public List<Task> searchTasksUsingQueryForUser(
            int userId, String keyword) {

        String search = keyword.toLowerCase();

        return getTasksByUserId(userId)
                .stream()
                .filter(task -> task.getTitle()
                        .toLowerCase()
                        .contains(search))
                .toList();
    }

    public List<Task> filterTasksForUser(
            int userId, String keyword, Boolean completed) {

        return getTasksByUserId(userId)
                .stream()
                .filter(task -> keyword == null
                        || keyword.isBlank()
                        || task.getTitle().toLowerCase()
                        .contains(keyword.toLowerCase()))
                .filter(task -> completed == null
                        || task.isCompleted() == completed)
                .toList();
    }

    // Existing general-purpose methods retained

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

    @Transactional
    public void deleteTaskForUser(int taskId, int userId) {
        getTaskByIdAndUserId(taskId, userId);
        repository.deleteById(taskId);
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

    @Transactional
    public Task updateTaskTitleForUser(
            int taskId, int userId, String newTitle) {

        Task task = getTaskByIdAndUserId(taskId, userId);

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



