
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

    @NotNull(message = "User ID is required")
    @Min(value = 1, message = "User ID must be greater than 0")
    private Integer userId;

    // No-argument constructor
    public CreateTaskRequest() {
    }

    // Parameterized constructor
    public CreateTaskRequest(Integer id, String title, Integer userId) {
        this.id = id;
        this.title = title;
        this.userId = userId;
    }

    // Getters
    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Integer getUserId() {
        return userId;
    }

    // Setters
    public void setId(Integer id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
}


