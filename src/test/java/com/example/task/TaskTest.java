

package com.example.task;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class TaskTest {

    Task task;
    User user;

    @BeforeEach
    public void setUp() {
        user = new User(1, "Test User", "test@example.com", "dummy-hash");
        task = new Task(1, "Test Task", user);
    }

    @Test
    public void testTaskCreation() {
        assertEquals(1, task.getId());
        assertEquals("Test Task", task.getTitle());
        assertFalse(task.isCompleted());
        assertEquals(user, task.getUser());
    }

    @Test
    public void testTaskCompletion() {
        Task myTask = new Task(2, "Another Task", user);

        myTask.complete();

        assertTrue(myTask.isCompleted());
    }

    @Test
    public void testTaskCompletionStatus() {
        Task myTask = new Task(3, "Third Task", user);

        assertFalse(myTask.isCompleted());

        myTask.complete();

        assertTrue(myTask.isCompleted());
    }

    @Test
    public void testTaskCreationWithInvalidID() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Task(-1, "Invalid Task", user)
        );
    }

    @Test
    public void testTaskCreationWithEmptyTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Task(1, "", user)
        );
    }

    @Test
    public void testTaskCreationWithNullTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Task(1, null, user)
        );
    }

    @Test
    public void testTaskCreationWithZeroID() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Task(0, "Zero ID Task", user)
        );
    }

    @Test
    public void testTaskCreationWithNullUser() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Task(1, "Task Without User", null)
        );
    }

    @Test
    public void TaskNotFoundExceptionTest() {
        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> {
                    throw new TaskNotFoundException("Task not found");
                }
        );

        assertEquals("Task not found", exception.getMessage());
    }

    @AfterEach
    public void teardown() {
        System.out.println("Test Completed");
    }

    @BeforeAll
    public static void beforeAllTests() {
        System.out.println("Starting Task Tests");
    }

    @AfterAll
    public static void afterAllTests() {
        System.out.println("All Task Tests Completed");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5})
    public void testTaskCreationWithValidIDs(int id) {
        Task myTask = new Task(id, "Task " + id, user);

        assertEquals(id, myTask.getId());
        assertEquals("Task " + id, myTask.getTitle());
    }
}
