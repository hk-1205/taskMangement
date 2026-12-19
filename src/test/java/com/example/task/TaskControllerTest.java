package com.example.task;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;

import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    // Helper method: create a database user before creating their task
    private void createTestUser(int userId) throws Exception {

        if (userRepository.findById(userId) != null) {
            return;
        }

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": %d,
                                    "name": "Test User",
                                    "email": "test%d@example.com",
                                    "password": "TestPassword123"
                                }
                                """.formatted(userId, userId)))
                .andExpect(status().isCreated());
    }

    // Helper method: authenticate as the registered database user's email
    private org.springframework.test.web.servlet.request.RequestPostProcessor
    authenticateAs(String email) {
        return SecurityMockMvcRequestPostProcessors.user(email);
    }

    // 1. Test public Hello API without authentication
    @Test
    @WithAnonymousUser
    void testGetHello() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Hello! Task Management API is running."
                ));
    }

    // 2. Test unauthenticated request is rejected
    @Test
    @WithAnonymousUser
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());
    }

    // 3. Test GET all tasks for authenticated user
    @Test
    void testGetAllTasks() throws Exception {
        createTestUser(9001);

        mockMvc.perform(get("/api/tasks")
                        .with(authenticateAs("test9001@example.com")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ));
    }

    // 4. Test POST - create valid task
    @Test
    void testCreateTask() throws Exception {
        createTestUser(9001);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("test9001@example.com"))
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

    // 5. Test GET task by ID
    @Test
    void testGetTaskById() throws Exception {
        createTestUser(9002);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("test9002@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9104,
                                    "title": "Test Task",
                                    "userId": 9002
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tasks/9104")
                        .with(authenticateAs("test9002@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(9104))
                .andExpect(jsonPath("$.title").value("Test Task"));
    }

    // 6. Test GET nonexistent task
    @Test
    void testGetTaskNotFound() throws Exception {
        createTestUser(9002);

        mockMvc.perform(get("/api/tasks/999999")
                        .with(authenticateAs("test9002@example.com")))
                .andExpect(status().isNotFound());
    }

    // 7. Test POST with invalid ID
    @Test
    void testCreateTaskWithInvalidId() throws Exception {
        createTestUser(9003);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("test9003@example.com"))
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

    // 8. Test POST with blank title
    @Test
    void testCreateTaskWithBlankTitle() throws Exception {
        createTestUser(9004);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("test9004@example.com"))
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

    // 9. Test POST with missing ID
    @Test
    void testCreateTaskWithMissingId() throws Exception {
        createTestUser(9005);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("test9005@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Missing ID Task",
                                    "userId": 9005
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    // 10. Test PATCH - update task title
    @Test
    void shouldUpdateTaskTitle() throws Exception {
        createTestUser(9006);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("test9006@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9106,
                                    "title": "Original Task",
                                    "userId": 9006
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/tasks/9106")
                        .with(authenticateAs("test9006@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Updated Task"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"));

        mockMvc.perform(get("/api/tasks/9106")
                        .with(authenticateAs("test9006@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    // 11. Test DELETE task
    @Test
    void shouldDeleteTask() throws Exception {
        createTestUser(9007);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("test9007@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9107,
                                    "title": "Task to Delete",
                                    "userId": 9007
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/tasks/9107")
                        .with(authenticateAs("test9007@example.com")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tasks/9107")
                        .with(authenticateAs("test9007@example.com")))
                .andExpect(status().isNotFound());
    }

    // 12. Test deleting nonexistent task
    @Test
    void shouldReturn404WhenDeletingNonexistentTask() throws Exception {
        createTestUser(9007);

        mockMvc.perform(delete("/api/tasks/999999")
                        .with(authenticateAs("test9007@example.com")))
                .andExpect(status().isNotFound());
    }
}