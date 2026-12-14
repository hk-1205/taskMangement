
package com.example.task;

import java.util.List;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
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

    public void deleteTask(int id) {
        Task task = repository.findById(id);

        if (task == null) {
            throw new TaskNotFoundException("Task not found with ID: " + id);
        }

        repository.deleteById(id);
    }
    public List<Task> filterTasks(String keyword, Boolean completed) {

        Specification<Task> specification =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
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
        System.out.println("PATCH endpoint called with title: " + newTitle);
        Task task = repository.findById(id);

        if (task == null) {
            throw new TaskNotFoundException("Task not found with ID: " + id);
        }

        task.updateTitle(newTitle);
        repository.save(task);
        System.out.println("Before update: " + task.getTitle());

        task.updateTitle(newTitle);

        System.out.println("After update: " + task.getTitle());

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

