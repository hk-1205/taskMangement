
package com.example.task;
import org.springframework.core.env.Environment;
import java.util.Arrays;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class SpringDemo {

    public static void main(String[] args) {


        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();

        context.getEnvironment().setActiveProfiles("dev");
        context.register(AppConfig.class);
        context.refresh();


        TaskService taskService = context.getBean(TaskService.class);
        TaskRepository repository =context.getBean(TaskRepository.class);

        Task task = new Task(101, "Learn Spring IoC");
        Task task2 = new Task(102, "Verify dependency injection");
        TaskProcessor t1 =context.getBean(TaskProcessor.class);
        TaskProcessor t2 =context.getBean(TaskProcessor.class);

        taskService.addTask(task2);
        TaskLogger tasklogger = context.getBean(TaskLogger.class);
        tasklogger.log("Spring Bean configuration successful");
        Environment environment = context.getEnvironment();
        String[] activeProfiles = context.getEnvironment().getActiveProfiles();
        System.out.println("Active profiles: "
                + Arrays.toString(activeProfiles));

        System.out.println("Application Name: "
                + environment.getProperty("app.name"));

        System.out.println("Application Version: "
                + environment.getProperty("app.version"));

        System.out.println("Environment: "
                + environment.getProperty("app.environment"));


        System.out.println(repository.findById(102).getTitle());

        taskService.addTask(task);

        Task result = taskService.getTaskById(101);
        System.out.println(t1 == t2);

        System.out.println("Task ID: " + result.getId());
        System.out.println("Task Title: " + result.getTitle());
        System.out.println("Completed: " + result.isCompleted());
        System.out.println(taskService.getClass().getName());
        System.out.println(repository.getClass().getName());

        // Step 4: Close the Spring container
        context.close();
    }
}

