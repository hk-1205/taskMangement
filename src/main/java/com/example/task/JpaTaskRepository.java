
package com.example.task;

import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Primary
public class JpaTaskRepository implements TaskRepository {

    private final TaskJpaRepository taskJpaRepository;

    // Constructor injection
    public JpaTaskRepository(TaskJpaRepository taskJpaRepository) {
        this.taskJpaRepository = taskJpaRepository;
    }

    @Override
    public void save(Task task) {
        taskJpaRepository.save(task);
    }

    @Override
    public Task findById(int id) {
        return taskJpaRepository.findById(id).orElse(null);
    }

    @Override
    public Task findByIdAndUserId(int taskId, int userId) {
        return taskJpaRepository.findByIdAndUserId(taskId, userId).orElse(null);
    }

    @Override
    public void deleteById(int id) {
        taskJpaRepository.deleteById(id);
    }

    @Override
    public List<Task> findAll() {
        return taskJpaRepository.findAll();
    }

    @Override
    public List<Task> findIncompleteTasks() {
        return taskJpaRepository.findByCompletedFalse();
    }

    @Override
    public List<Task> findCompletedTasks() {
        return taskJpaRepository.findByCompletedTrue();
    }

    @Override
    public Page<Task> getAllTasks(Pageable pageable) {
        return taskJpaRepository.findAll(pageable);
    }

    @Override
    public List<Task> findByTitleContaining(String keyword) {
        return taskJpaRepository.findByTitleContaining(keyword);
    }

    @Override
    public List<Task> findByTitleStartingWith(String keyword) {
        return taskJpaRepository.findByTitleStartingWith(keyword);
    }

    @Override
    public List<Task> searchByTitle(String keyword) {
        return taskJpaRepository.searchByTitle(keyword);
    }

    @Override
    public List<Task> filterTasks(Specification<Task> specification) {
        return taskJpaRepository.findAll(specification);
    }
}
