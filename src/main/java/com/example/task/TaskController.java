


package com.example.task;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(@PathVariable int id) {
        Task task = taskService.getTaskById(id);

        TaskResponseDTO response = new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.isCompleted()
        );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/tasks/{id}")
    public ResponseEntity<TaskResponseDTO> updateTaskTitle(
            @PathVariable int id,
            @RequestBody @Valid UpdateTaskTitleRequest request
    ) {
        Task task = taskService.updateTaskTitle(id, request.getTitle());

        TaskResponseDTO response = new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.isCompleted()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/tasks")
    public ResponseEntity<TaskResponseDTO> createTask(
            @RequestBody @Valid CreateTaskRequest request
    ) {
        Task task = taskService.createTask(
                request.getId(),
                request.getTitle(),
                request.getUserId()
        );

        TaskResponseDTO response = new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.isCompleted()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponseDTO> createUser(
            @RequestBody @Valid RegisterUserRequest request
    ) {
        User user = taskService.registerUser(request);

        UserResponseDTO response = new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable int id) {
        taskService.deleteTask(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tasks/page")
    public ResponseEntity<Page<TaskResponseDTO>> getTasksPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<TaskResponseDTO> response = taskService.getAllTasks(pageable)
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/tasks/search")
    public List<TaskResponseDTO> searchTasks(@RequestParam String keyword) {
        return taskService.searchTasksByTitle(keyword).stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }

    @GetMapping("/tasks/search/start")
    public List<TaskResponseDTO> searchTasksStartingWith(
            @RequestParam String keyword
    ) {
        return taskService.searchTasksStartingWith(keyword).stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }

    @GetMapping("/tasks/search/query")
    public List<TaskResponseDTO> searchTasksUsingQuery(
            @RequestParam String keyword
    ) {
        return taskService.searchTasksUsingQuery(keyword).stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }

    @GetMapping("/tasks/incomplete")
    public List<TaskResponseDTO> getIncompleteTasks() {
        return taskService.getIncompleteTasks().stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }

    @GetMapping("/tasks/completed")
    public List<TaskResponseDTO> getCompletedTasks() {
        return taskService.getCompletedTasks().stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }

    @GetMapping("/tasks/filter")
    public List<TaskResponseDTO> filterTasks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean completed
    ) {
        return taskService.filterTasks(keyword, completed).stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }
}
