
package com.example.task;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TaskRepository {

    void save(Task task);

    Task findById(int id);

    // Find a task only if it belongs to the specified user
    Task findByIdAndUserId(int taskId, int userId);

    void deleteById(int id);

    List<Task> findAll();

    List<Task> findIncompleteTasks();

    Page<Task> getAllTasks(Pageable pageable);

    List<Task> findByTitleContaining(String keyword);

    List<Task> findByTitleStartingWith(String keyword);

    List<Task> searchByTitle(String keyword);

    List<Task> findCompletedTasks();

    List<Task> filterTasks(Specification<Task> specification);
}


