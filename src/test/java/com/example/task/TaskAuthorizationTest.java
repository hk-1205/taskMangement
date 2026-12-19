package com.example.task;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;

import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

@SpringBootTest
@AutoConfigureMockMvc
class TaskAuthorizationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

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
                                    "email": "security%d@example.com",
                                    "password": "TestPassword123"
                                }
                                """.formatted(userId, userId)))
                .andExpect(status().isCreated());
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor
    authenticateAs(String email) {
        return SecurityMockMvcRequestPostProcessors.user(email);
    }

    @Test
    void userCannotAccessAnotherUsersTask() throws Exception {
        createTestUser(9201);
        createTestUser(9202);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("security9201@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9203,
                                    "title": "Private Task",
                                    "userId": 9201
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tasks/9203")
                        .with(authenticateAs("security9202@example.com")))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotUpdateAnotherUsersTask() throws Exception {
        createTestUser(9201);
        createTestUser(9202);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("security9201@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9204,
                                    "title": "Original Task",
                                    "userId": 9201
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/tasks/9204")
                        .with(authenticateAs("security9202@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Hacked Task"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotDeleteAnotherUsersTask() throws Exception {
        createTestUser(9201);
        createTestUser(9202);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("security9201@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9205,
                                    "title": "Protected Task",
                                    "userId": 9201
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/tasks/9205")
                        .with(authenticateAs("security9202@example.com")))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/tasks/9205")
                        .with(authenticateAs("security9201@example.com")))
                .andExpect(status().isOk());
    }
    @Test
    void userOnlyGetsTheirOwnTasks() throws Exception {
        createTestUser(9301);
        createTestUser(9302);

        // User A creates a task
        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("security9301@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "id": 9303,
                                "title": "My Private Task",
                                "userId": 9301
                            }
                            """))
                .andExpect(status().isCreated());

        // User B creates a task
        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("security9302@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "id": 9304,
                                "title": "Another Users Task",
                                "userId": 9302
                            }
                            """))
                .andExpect(status().isCreated());

        // User A requests their task list
        mockMvc.perform(get("/api/tasks")
                        .with(authenticateAs("security9301@example.com")))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString("My Private Task")
                ))
                .andExpect(content().string(
                        org.hamcrest.Matchers.not(
                                org.hamcrest.Matchers.containsString(
                                        "Another Users Task"
                                )
                        )
                ));
    }
}
