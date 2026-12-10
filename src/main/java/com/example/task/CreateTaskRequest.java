
package com.example.task;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateTaskRequest {

    @NotNull(message = "Task ID is required")
    @Min(value = 1, message = "Task ID must be greater than 0")
    private Integer id;

    @NotBlank(message = "Task title cannot be blank")
    private String title;

    // No-argument constructor
    public CreateTaskRequest() {
    }

    // Parameterized constructor
    public CreateTaskRequest(Integer id, String title) {
        this.id = id;
        this.title = title;
    }

    // Getters
    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    // Setters
    public void setId(Integer id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}


