
package com.example.task;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.List;


@RestController
@RequestMapping("/api")

public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello! Task Management API is running.";
    }

    @GetMapping("/tasks")
    public List<TaskResponseDTO> getAllTasks() {
        return taskService.getAllTasks().stream()
                .map(task -> new TaskResponseDTO(task.getId(), task.getTitle(), task.isCompleted()))
                .toList();
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(@PathVariable int id) {
        Task task = taskService.getTaskById(id);
        TaskResponseDTO response = new TaskResponseDTO(task.getId(), task.getTitle(), task.isCompleted());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/tasks")
    public ResponseEntity<TaskResponseDTO> createTask(@RequestBody @Valid CreateTaskRequest request) {
        Task task = taskService.createTask(request.getId(), request.getTitle(), request.getUserId());
        TaskResponseDTO response = new TaskResponseDTO(task.getId(), task.getTitle(), task.isCompleted());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody @Valid User user) {
        taskService.addUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }
}

