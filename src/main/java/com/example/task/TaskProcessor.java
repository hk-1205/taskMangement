package com.example.task;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class TaskProcessor {

    private final TaskService taskService;

    public TaskProcessor(TaskService taskService) {
        this.taskService = taskService;
        System.out.println("TaskProcessor instance created!");
    }
    public void processTask(int id) {
       System.out.print(taskService.getTaskById(id));


        // Print task title
        System.out.print(taskService.getTaskById(id).getTitle());

        // Print completion status
        System.out.print(taskService.getTaskById(id).isCompleted());

        // Handle TaskNotFoundException
        try {
            taskService.getTaskById(id);
        } catch (TaskNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

}
