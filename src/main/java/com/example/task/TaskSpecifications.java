
package com.example.task;

import org.springframework.data.jpa.domain.Specification;

public class TaskSpecifications {

    public static Specification<Task> hasTitle(String keyword) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")),
                        "%" + keyword.toLowerCase() + "%"
                );
    }

    public static Specification<Task> isCompleted(boolean completed) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("completed"),
                        completed
                );
    }
}
