
package com.example.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserRegistrationIntegrationTest {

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

    @Test
    void shouldRegisterUserAndStoreBCryptPassword() throws Exception {

        int userId = ThreadLocalRandom.current()
                .nextInt(10_000_000, 100_000_000);

        String email = "integration-" + UUID.randomUUID() + "@example.com";

        String rawPassword = "IntegrationPassword123";

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": %d,
                                    "name": "Integration User",
                                    "email": "%s",
                                    "password": "%s"
                                }
                                """.formatted(userId, email, rawPassword)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.name").value("Integration User"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());

        User savedUser = userRepository.findById(userId);

        org.junit.jupiter.api.Assertions.assertNotNull(savedUser);

        String storedPasswordHash = savedUser.getPasswordHash();

        org.junit.jupiter.api.Assertions.assertNotNull(storedPasswordHash);

        org.junit.jupiter.api.Assertions.assertNotEquals(
                rawPassword,
                storedPasswordHash
        );

        org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
                passwordEncoder =
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();

        org.junit.jupiter.api.Assertions.assertTrue(
                passwordEncoder.matches(rawPassword, storedPasswordHash)
        );
    }
}
