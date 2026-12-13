
package com.example.task;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskJpaRepository extends JpaRepository<Task, Integer> {

    List<Task> findByCompletedFalse();

}

