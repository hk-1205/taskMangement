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
        String email = "security" + userId + "@example.com";

        User existingUser = userRepository.findById(userId);

        if (existingUser != null) {
            if (email.equalsIgnoreCase(existingUser.getEmail())) {
                return;
            }

            throw new IllegalStateException(
                    "Test user ID " + userId
                            + " already exists with a different email: "
                            + existingUser.getEmail()
            );
        }

        if (userRepository.findByEmail(email) != null) {
            throw new IllegalStateException(
                    "Test email already exists for another user: " + email
            );
        }

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "id": %d,
                                "name": "Test User",
                                "email": "%s",
                                "password": "TestPassword123"
                            }
                            """.formatted(userId, email)))
                .andExpect(status().isCreated());
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor
    authenticateAs(String email) {
        return SecurityMockMvcRequestPostProcessors.user(email);
    }

    @Test
    void userCannotAccessAnotherUsersTask() throws Exception {
        createTestUser(9501);
        createTestUser(9502);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("security9501@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9503,
                                    "title": "Private Task",
                                    "userId": 9501
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tasks/9503")
                        .with(authenticateAs("security9502@example.com")))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotUpdateAnotherUsersTask() throws Exception {
        createTestUser(9501);
        createTestUser(9502);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("security9501@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9504,
                                    "title": "Original Task",
                                    "userId": 9501
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/tasks/9504")
                        .with(authenticateAs("security9502@example.com"))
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
        createTestUser(9501);
        createTestUser(9502);

        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("security9501@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 9505,
                                    "title": "Protected Task",
                                    "userId": 9501
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/tasks/9505")
                        .with(authenticateAs("security9502@example.com")))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/tasks/9505")
                        .with(authenticateAs("security9501@example.com")))
                .andExpect(status().isOk());
    }
    @Test
    void userOnlyGetsTheirOwnTasks() throws Exception {
        createTestUser(9501);
        createTestUser(9502);

        // User A creates a task
        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("security9501@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "id": 9503,
                                "title": "My Private Task",
                                "userId": 9501
                            }
                            """))
                .andExpect(status().isCreated());

        // User B creates a task
        mockMvc.perform(post("/api/tasks")
                        .with(authenticateAs("security9502@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "id": 9504,
                                "title": "Another Users Task",
                                "userId": 9502
                            }
                            """))
                .andExpect(status().isCreated());

        // User A requests their task list
        mockMvc.perform(get("/api/tasks")
                        .with(authenticateAs("security9501@example.com")))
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
