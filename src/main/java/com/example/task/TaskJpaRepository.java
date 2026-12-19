
package com.example.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TaskJpaRepository
        extends JpaRepository<Task, Integer>,
        JpaSpecificationExecutor<Task> {

    List<Task> findByCompletedFalse();

    List<Task> findByCompletedTrue();

    List<Task> findByTitleContaining(String keyword);

    List<Task> findByTitleStartingWith(String keyword);
    Optional<Task> findByIdAndUserId(int taskId, int userId);

    @Query("SELECT t FROM Task t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Task> searchByTitle(@Param("keyword") String keyword);

    @Query(value = "SELECT * FROM tasks WHERE completed = false",
            nativeQuery = true)
    List<Task> findIncompleteTasksUsingSQL();
}


