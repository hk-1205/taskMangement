package com.example.task;

import org.springframework.context.annotation.Primary;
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


}