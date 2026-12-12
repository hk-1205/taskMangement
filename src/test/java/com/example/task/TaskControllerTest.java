
package com.example.task;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Helper method: create a user before creating their task
    private void createTestUser(int userId) throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": %d,
                                    "name": "Test User"
                                }
                                """.formatted(userId)))
                .andExpect(status().isCreated());
    }

    // 1. Test Hello API
    @Test
    void testGetHello() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Hello! Task Management API is running."
                ));
    }

    // 2. Test GET all tasks
    @Test
    void testGetAllTasks() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ));
    }

    // 3. Test POST - create valid task
    @Test
    void testCreateTask() throws Exception {
        createTestUser(9001);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9103,
                                    "title": "Learn Integration Testing",
                                    "userId": 9001
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9103))
                .andExpect(jsonPath("$.title")
                        .value("Learn Integration Testing"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    // 4. Test GET task by ID
    @Test
    void testGetTaskById() throws Exception {
        createTestUser(9002);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9104,
                                    "title": "Test Task",
                                    "userId": 9002
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tasks/9104"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(9104))
                .andExpect(jsonPath("$.title").value("Test Task"));
    }

    // 5. Test GET nonexistent task
    @Test
    void testGetTaskNotFound() throws Exception {
        mockMvc.perform(get("/api/tasks/999999"))
                .andExpect(status().isNotFound());
    }

    // 6. Test POST with invalid ID
    @Test
    void testCreateTaskWithInvalidId() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": -1,
                                    "title": "Invalid Task",
                                    "userId": 9003
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    // 7. Test POST with blank title
    @Test
    void testCreateTaskWithBlankTitle() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9105,
                                    "title": "",
                                    "userId": 9004
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    // 8. Test POST with missing ID
    @Test
    void testCreateTaskWithMissingId() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Missing ID Task",
                                    "userId": 9005
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
