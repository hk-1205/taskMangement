
        package com.example.task;

import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class TaskService {

    private static final Logger logger =
            LoggerFactory.getLogger(TaskService.class);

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

    // =========================
    // USER REGISTRATION
    // =========================

    @Transactional
    public User registerUser(RegisterUserRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.findByEmail(email) != null) {
            logger.warn("Registration attempted with an existing email");
            throw new IllegalArgumentException("Email is already registered");
        }

        String hashedPassword =
                passwordEncoder.encode(request.getPassword());

        User user = new User(
                request.getId(),
                request.getName(),
                email,
                hashedPassword
        );

        userRepository.save(user);

        logger.info("User registered with ID {}", user.getId());

        return user;
    }

    public User getUserById(int id) {

        User user = userRepository.findById(id);

        if (user == null) {
            logger.warn("User not found with ID {}", id);
            throw new IllegalArgumentException(
                    "User not found with ID: " + id
            );
        }

        return user;
    }

    public int getUserIdByEmail(String email) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            logger.warn("Authenticated user could not be found");
            throw new IllegalArgumentException(
                    "Authenticated user not found"
            );
        }

        return user.getId();
    }

    // =========================
    // TASK CREATION
    // =========================

    @Transactional
    public void addTask(Task task) {

        repository.save(task);

        logger.info("Task created with ID {}", task.getId());
    }

    @Transactional
    public Task createTask(int id, String title, int userId) {

        User user = getUserById(userId);

        Task task = new Task(id, title, user);

        repository.save(task);

        logger.info(
                "Task created with ID {} for user ID {}",
                id,
                userId
        );

        return task;
    }

    // =========================
    // TASK RETRIEVAL
    // =========================

    public Task getTaskById(int id) {

        Task task = repository.findById(id);

        if (task == null) {
            logger.warn("Task not found with ID {}", id);

            throw new TaskNotFoundException(
                    "Task not found with ID: " + id
            );
        }

        return task;
    }

    @Transactional(readOnly = true)
    public Task getTaskByIdAndUserId(int taskId, int userId) {

        Task task = repository.findByIdAndUserId(taskId, userId);

        if (task == null) {
            logger.warn(
                    "Task {} not found for user {}",
                    taskId,
                    userId
            );

            throw new TaskNotFoundException(
                    "Task not found with ID: " + taskId
            );
        }

        return task;
    }

    public List<Task> getAllTasks() {

        return repository.findAll();
    }

    public Page<Task> getAllTasks(Pageable pageable) {

        return repository.getAllTasks(pageable);
    }

    // =========================
    // USER-SPECIFIC TASK LIST
    // =========================

    public List<Task> getTasksByUserId(int userId) {

        return repository.findAll()
                .stream()
                .filter(task -> task.getUser() != null)
                .filter(task -> task.getUser().getId() == userId)
                .toList();
    }

    public Page<Task> getTasksByUserId(
            int userId,
            Pageable pageable) {

        List<Task> userTasks = getTasksByUserId(userId);

        int start = (int) pageable.getOffset();

        if (start >= userTasks.size()) {
            return new PageImpl<>(
                    List.of(),
                    pageable,
                    userTasks.size()
            );
        }

        int end = Math.min(
                start + pageable.getPageSize(),
                userTasks.size()
        );

        return new PageImpl<>(
                userTasks.subList(start, end),
                pageable,
                userTasks.size()
        );
    }

    // =========================
    // COMPLETED / INCOMPLETE
    // =========================

    public List<Task> getIncompleteTasks() {

        return repository.findIncompleteTasks();
    }

    public List<Task> getCompletedTasks() {

        return repository.findCompletedTasks();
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

    // =========================
    // TASK SEARCH
    // =========================

    public List<Task> searchTasksByTitle(String keyword) {

        return repository.findByTitleContaining(keyword);
    }

    public List<Task> searchTasksStartingWith(String keyword) {

        return repository.findByTitleStartingWith(keyword);
    }

    public List<Task> searchTasksUsingQuery(String keyword) {

        return repository.searchByTitle(keyword);
    }

    public List<Task> searchTasksByUserId(
            int userId,
            String keyword) {

        return getTasksByUserId(userId)
                .stream()
                .filter(task -> task.getTitle() != null)
                .filter(task -> task.getTitle()
                        .toLowerCase()
                        .contains(keyword.toLowerCase()))
                .toList();
    }

    public List<Task> searchTasksStartingWithUserId(
            int userId,
            String keyword) {

        return getTasksByUserId(userId)
                .stream()
                .filter(task -> task.getTitle() != null)
                .filter(task -> task.getTitle()
                        .toLowerCase()
                        .startsWith(keyword.toLowerCase()))
                .toList();
    }

    public List<Task> searchTasksUsingQueryForUser(
            int userId,
            String keyword) {

        return searchTasksByUserId(userId, keyword);
    }

    // =========================
    // TASK FILTERING
    // =========================

    public List<Task> filterTasks(
            String keyword,
            Boolean completed) {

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

    public List<Task> filterTasksForUser(
            int userId,
            String keyword,
            Boolean completed) {

        return getTasksByUserId(userId)
                .stream()
                .filter(task ->
                        keyword == null
                                || keyword.isBlank()
                                || task.getTitle()
                                .toLowerCase()
                                .contains(keyword.toLowerCase())
                )
                .filter(task ->
                        completed == null
                                || task.isCompleted() == completed
                )
                .toList();
    }

    // =========================
    // TASK DELETION
    // =========================

    @Transactional
    public void deleteTask(int id) {

        Task task = repository.findById(id);

        if (task == null) {
            logger.warn("Attempted to delete missing task {}", id);

            throw new TaskNotFoundException(
                    "Task not found with ID: " + id
            );
        }

        repository.deleteById(id);

        logger.info("Task deleted with ID {}", id);
    }

    @Transactional
    public void deleteTaskForUser(int taskId, int userId) {

        Task task = getTaskByIdAndUserId(taskId, userId);

        repository.deleteById(task.getId());

        logger.info(
                "Task {} deleted by owner user {}",
                taskId,
                userId
        );
    }

    // =========================
    // TASK TITLE UPDATE
    // =========================

    @Transactional
    public Task updateTaskTitle(int id, String newTitle) {

        Task task = repository.findById(id);

        if (task == null) {
            logger.warn("Attempted to update missing task {}", id);

            throw new TaskNotFoundException(
                    "Task not found with ID: " + id
            );
        }

        task.updateTitle(newTitle);

        repository.save(task);

        logger.info("Task title updated for task ID {}", id);

        return task;
    }

    @Transactional
    public Task updateTaskTitleForUser(
            int taskId,
            int userId,
            String newTitle) {

        Task task = getTaskByIdAndUserId(taskId, userId);

        task.updateTitle(newTitle);

        repository.save(task);

        logger.info(
                "Task {} title updated by owner user {}",
                taskId,
                userId
        );

        return task;
    }

    // =========================
    // LIFECYCLE LOGGING
    // =========================

    @PostConstruct
    public void initialize() {

        logger.info("TaskService bean initialized");
    }

    @PreDestroy
    public void destroy() {

        logger.info("TaskService bean is being destroyed");
    }
}
