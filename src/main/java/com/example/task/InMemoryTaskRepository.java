
package com.example.task;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;

@Repository
public class InMemoryTaskRepository implements TaskRepository {

    private final Map<Integer, Task> taskMap = new HashMap<>();

    @Override
    public void save(Task task) {
        taskMap.put(task.getId(), task);
    }

    @Override
    public Task findById(int id) {
        return taskMap.get(id);
    }

    @Override
    public Task findByIdAndUserId(int taskId, int userId) {
        Task task = taskMap.get(taskId);

        if (task == null || task.getUser() == null) {
            return null;
        }

        if (task.getUser().getId() != userId) {
            return null;
        }

        return task;
    }

    @Override
    public void deleteById(int id) {
        taskMap.remove(id);
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(taskMap.values());
    }

    @Override
    public List<Task> findIncompleteTasks() {
        return taskMap.values()
                .stream()
                .filter(task -> !task.isCompleted())
                .toList();
    }

    @Override
    public Page<Task> getAllTasks(Pageable pageable) {
        List<Task> tasks = findAll();

        int start = (int) pageable.getOffset();

        if (start >= tasks.size()) {
            return new PageImpl<>(List.of(), pageable, tasks.size());
        }

        int end = Math.min(start + pageable.getPageSize(), tasks.size());

        return new PageImpl<>(
                tasks.subList(start, end),
                pageable,
                tasks.size()
        );
    }

    @Override
    public List<Task> findByTitleContaining(String keyword) {
        return taskMap.values().stream()
                .filter(task -> task.getTitle().contains(keyword))
                .toList();
    }

    @Override
    public List<Task> findByTitleStartingWith(String keyword) {
        return taskMap.values().stream()
                .filter(task -> task.getTitle().startsWith(keyword))
                .toList();
    }

    @Override
    public List<Task> searchByTitle(String keyword) {
        String search = keyword.toLowerCase();

        return taskMap.values().stream()
                .filter(task -> task.getTitle().toLowerCase().contains(search))
                .toList();
    }

    @Override
    public List<Task> findCompletedTasks() {
        return taskMap.values()
                .stream()
                .filter(Task::isCompleted)
                .toList();
    }

    @Override
    public List<Task> filterTasks(Specification<Task> specification) {
        throw new UnsupportedOperationException(
                "Dynamic JPA Specifications are not supported by InMemoryTaskRepository"
        );
    }
}


