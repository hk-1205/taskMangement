
package com.example.task;

public class DependencyInjection {

    private final TaskRepository repository;
    private final TaskService taskService;

    public DependencyInjection() {

        // Create the repository object
        this.repository = new InMemoryTaskRepository();

        // Inject the repository into TaskService
        this.taskService = new TaskService(repository);
    }
    public void demonstrateDependencyInjection() {

        Task task = new Task(101, "Practice Dependency Injection");

        taskService.addTask(task);

        Task result = taskService.getTaskById(101);

        System.out.println(result.getTitle());
    }
    public static void main(String[] args) {

        DependencyInjection demo = new DependencyInjection();

        demo.demonstrateDependencyInjection();
    }
}

