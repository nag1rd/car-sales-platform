package ru.nagirniy;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Disabled("Legacy test from previous lab uses outdated REST contract and security setup")
class CustomOrderControllerIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_db")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateCustomOrder() throws Exception {
        String requestBody = """
                {
                  "clientId": "11111111-1111-1111-1111-111111111111",
                  "managerId": "22222222-2222-2222-2222-222222222222",
                  "carModelId": "55555555-5555-5555-5555-555555555555",
                  "options": [
                    {
                      "componentType": "Interior",
                      "componentOptionId": "66666666-6666-6666-6666-666666666666"
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/custom-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.clientId").value("11111111-1111-1111-1111-111111111111"))
                .andExpect(jsonPath("$.managerId").value("22222222-2222-2222-2222-222222222222"))
                .andExpect(jsonPath("$.status").value("Issued"));
    }
}
