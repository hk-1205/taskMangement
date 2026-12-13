package com.example.task;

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

    private final Map<Integer, Task> taskMap = new HashMap<>();;

    @Override
    public void save(Task task) {
        taskMap.put(task.getId(), task);
    }

    @Override
    public Task findById(int id) {
        return taskMap.get(id);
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
}
