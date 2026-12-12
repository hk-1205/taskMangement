

package com.example.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskServiceTest {

    private TaskService taskService;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        TaskRepository repository = new InMemoryTaskRepository();
        userRepository = mock(UserRepository.class);

        taskService = new TaskService(repository, userRepository);
    }

    @Test
    void shouldAddTask() {
        User user = new User(1, "Test User");
        Task task = new Task(1, "Learn Spring", user);

        taskService.addTask(task);

        assertEquals(task, taskService.getTaskById(1));
    }

    @Test
    void shouldGetTaskById() {
        User user = new User(1, "Test User");
        Task task = new Task(2, "Learn Java", user);

        taskService.addTask(task);

        Task result = taskService.getTaskById(2);

        assertEquals(2, result.getId());
        assertEquals("Learn Java", result.getTitle());
    }

    @Test
    void shouldThrowExceptionWhenTaskDoesNotExist() {
        assertThrows(
                TaskNotFoundException.class,
                () -> taskService.getTaskById(100)
        );
    }

    @Test
    void shouldGetAllTasks() {
        User user = new User(1, "Test User");

        Task task1 = new Task(1, "Learn Java", user);
        Task task2 = new Task(2, "Learn Spring", user);

        taskService.addTask(task1);
        taskService.addTask(task2);

        List<Task> tasks = taskService.getAllTasks();

        assertEquals(2, tasks.size());
        assertTrue(tasks.contains(task1));
        assertTrue(tasks.contains(task2));
    }

    @Test
    void shouldDeleteTask() {
        User user = new User(1, "Test User");
        Task task = new Task(1, "Learn Java", user);

        taskService.addTask(task);
        taskService.deleteTask(1);

        assertThrows(
                TaskNotFoundException.class,
                () -> taskService.getTaskById(1)
        );
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingTask() {
        assertThrows(
                TaskNotFoundException.class,
                () -> taskService.deleteTask(100)
        );
    }

    @Test
    void shouldCreateTaskForExistingUser() {
        User user = new User(10, "Test User");

        when(userRepository.findById(10)).thenReturn(user);

        Task task = taskService.createTask(5, "Learn JPA", 10);

        assertEquals(5, task.getId());
        assertEquals("Learn JPA", task.getTitle());
        assertEquals(user, task.getUser());

        verify(userRepository).findById(10);
    }
}
