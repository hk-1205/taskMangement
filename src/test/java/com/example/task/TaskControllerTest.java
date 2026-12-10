package com.example.task;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Test 1: Hello endpoint
    @Test
    void testGetHello() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Hello! Task Management API is running."));
    }

    // Test 2: Get all tasks
    @Test
    void testGetAllTasks() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON));
    }

    // Test 3: Create a task
    @Test
    void testCreateTask() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 101,
                                    "title": "Learn MockMvc"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.title").value("Learn MockMvc"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    // Test 4: Get a task by ID
    @Test
    void testGetTaskById() throws Exception {
        mockMvc.perform(get("/api/tasks/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.title").value("Learn MockMvc"));
    }

    // Test 5: Get a task that does not exist
    @Test
    void testGetTaskNotFound() throws Exception {
        mockMvc.perform(get("/api/tasks/9999"))
                .andExpect(status().isNotFound());
    }

    // Test 6: Create a task with invalid ID
    @Test
    void testCreateTaskWithInvalidId() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": -1,
                                    "title": "Invalid task"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    // Test 7: Create a task with blank title
    @Test
    void testCreateTaskWithBlankTitle() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 102,
                                    "title": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}

