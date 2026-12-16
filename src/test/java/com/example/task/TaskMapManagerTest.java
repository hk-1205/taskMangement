

package com.example.task;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TaskMapManagerTest {

    @Test
    public void testAddTask() {
        TaskMapManager tasktest = new TaskMapManager();
        User user = new User(1, "Test User", "test1@example.com", "dummy-hash");
        Task task = new Task(101, "get msg from udyan", user);

        tasktest.addTask(task);

        assertTrue(tasktest.containsTask(101));
        assertEquals(1, tasktest.size());
    }

    @Test
    public void testGetTaskById() {
        TaskMapManager tasktest = new TaskMapManager();
        User user = new User(1, "Test User", "test2@example.com", "dummy-hash");
        Task task = new Task(101, "learn hashmap", user);

        tasktest.addTask(task);

        assertEquals(task, tasktest.getTaskById(101));
    }

    @Test
    public void testGetTaskByIdNotFound() {
        TaskMapManager tasktest = new TaskMapManager();

        assertNull(tasktest.getTaskById(101));
    }

    @Test
    public void testContainsTask() {
        TaskMapManager tasktest = new TaskMapManager();
        User user = new User(1, "Test User", "test3@example.com", "dummy-hash");
        Task task = new Task(101, "learn hashmap", user);

        tasktest.addTask(task);

        assertTrue(tasktest.containsTask(101));
        assertFalse(tasktest.containsTask(102));
    }

    @Test
    public void testRemoveTaskById() {
        TaskMapManager tasktest = new TaskMapManager();
        User user = new User(1, "Test User", "test4@example.com", "dummy-hash");
        Task task = new Task(101, "learn hashmap", user);

        tasktest.addTask(task);
        tasktest.removeTaskById(101);

        assertFalse(tasktest.containsTask(101));
        assertEquals(0, tasktest.size());
    }

    @Test
    public void testIsEmpty() {
        TaskMapManager tasktest = new TaskMapManager();

        assertTrue(tasktest.isEmpty());

        User user = new User(1, "Test User", "test5@example.com", "dummy-hash");
        Task task = new Task(101, "learn hashmap", user);

        tasktest.addTask(task);

        assertFalse(tasktest.isEmpty());
    }

    @Test
    public void testDuplicateTaskId() {
        TaskMapManager tasktest = new TaskMapManager();
        User user = new User(1, "Test User", "test6@example.com", "dummy-hash");

        Task task1 = new Task(101, "learn hashmap", user);
        Task task2 = new Task(101, "learn hashmap again", user);

        tasktest.addTask(task1);
        tasktest.addTask(task2);

        assertEquals(1, tasktest.size());
        assertEquals(task2, tasktest.getTaskById(101));
    }
}
