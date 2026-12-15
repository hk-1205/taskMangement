
package com.example.task;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Index;
@Entity

@Table(
        name = "tasks",
        indexes = {
                @Index(name = "idx_task_title", columnList = "title")
        }
)
public class Task {

    @Id
    private int id;

    @Column(nullable = false)
    private String title;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private boolean completed;

    // Required by JPA / Hibernate
    protected Task() {
    }

    // Constructor used by our application
    public Task(int id, String title, User user) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID must be greater than 0");
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }

        if (user == null) {
            throw new IllegalArgumentException("Task must belong to a user");
        }

        this.user = user;
        this.id = id;
        this.title = title;
        this.completed = false;

        user.addTask(this);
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

    public User getUser() {
        return user;
    }

    // Update only the title of an existing task
    public void updateTitle(String newTitle) {

        if (newTitle == null || newTitle.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }

        this.title = newTitle;
    }
}


