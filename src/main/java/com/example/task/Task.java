
package com.example.task;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    private int id;

    @Column(nullable = false)
    private String title;

    private boolean completed;

    // Required by JPA / Hibernate
    protected Task() {
    }

    // Constructor used by our application
    public Task(int id, String title) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID must be greater than 0");
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }

        this.id = id;
        this.title = title;
        this.completed = false;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void complete() {
        this.completed = true;
    }
}


