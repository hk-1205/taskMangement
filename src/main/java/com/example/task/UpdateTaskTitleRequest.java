package com.example.task;
import jakarta.validation.constraints.NotBlank;

public class UpdateTaskTitleRequest {
    @NotBlank(message = "Title cannot be blank")
    private String title;
    public UpdateTaskTitleRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
