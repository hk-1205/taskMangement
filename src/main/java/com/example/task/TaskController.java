package com.example.task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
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
    public List<TaskResponseDTO> getAllTasks(
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        return taskService.getTasksByUserId(userId)
                .stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(
            @PathVariable int id,
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        Task task = taskService.getTaskByIdAndUserId(id, userId);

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
            @RequestBody @Valid UpdateTaskTitleRequest request,
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        Task task = taskService.updateTaskTitleForUser(
                id,
                userId,
                request.getTitle()
        );

        TaskResponseDTO response = new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.isCompleted()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/tasks")
    public ResponseEntity<TaskResponseDTO> createTask(
            @RequestBody @Valid CreateTaskRequest request,
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        Task task = taskService.createTask(
                request.getId(),
                request.getTitle(),
                userId
        );

        TaskResponseDTO response = new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.isCompleted()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponseDTO> createUser(
            @RequestBody @Valid RegisterUserRequest request) {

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
    public ResponseEntity<Void> deleteTask(
            @PathVariable int id,
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        taskService.deleteTaskForUser(id, userId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tasks/page")
    public ResponseEntity<Page<TaskResponseDTO>> getTasksPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<TaskResponseDTO> response =
                taskService.getTasksByUserId(userId, pageable)
                        .map(task -> new TaskResponseDTO(
                                task.getId(),
                                task.getTitle(),
                                task.isCompleted()
                        ));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/tasks/search")
    public List<TaskResponseDTO> searchTasks(
            @RequestParam String keyword,
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        return taskService.searchTasksByUserId(userId, keyword)
                .stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }

    @GetMapping("/tasks/search/start")
    public List<TaskResponseDTO> searchTasksStartingWith(
            @RequestParam String keyword,
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        return taskService.searchTasksStartingWithUserId(userId, keyword)
                .stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }

    @GetMapping("/tasks/search/query")
    public List<TaskResponseDTO> searchTasksUsingQuery(
            @RequestParam String keyword,
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        return taskService.searchTasksUsingQueryForUser(userId, keyword)
                .stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }

    @GetMapping("/tasks/incomplete")
    public List<TaskResponseDTO> getIncompleteTasks(
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        return taskService.getIncompleteTasksForUser(userId)
                .stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }

    @GetMapping("/tasks/completed")
    public List<TaskResponseDTO> getCompletedTasks(
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        return taskService.getCompletedTasksForUser(userId)
                .stream()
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
            @RequestParam(required = false) Boolean completed,
            Authentication authentication) {

        int userId = taskService.getUserIdByEmail(authentication.getName());

        return taskService.filterTasksForUser(userId, keyword, completed)
                .stream()
                .map(task -> new TaskResponseDTO(
                        task.getId(),
                        task.getTitle(),
                        task.isCompleted()
                ))
                .toList();
    }
}


