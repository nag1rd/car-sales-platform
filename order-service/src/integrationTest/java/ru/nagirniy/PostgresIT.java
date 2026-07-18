package ru.nagirniy;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.persistence.entity.UserEntity;
import ru.nagirniy.persistence.repository.UserJpaRepository;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Testcontainers
@Disabled("Legacy repository smoke test from previous lab")
class PostgresIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @Test
    void canConnectAndQuery() throws Exception {
        try (Connection connection = DriverManager.getConnection(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword())) {

            ResultSet rs = connection.createStatement().executeQuery("select 1");
            rs.next();
            assertEquals(1, rs.getInt(1));
        }
    }

    @Autowired
    private UserJpaRepository userJpaRepository;

    @Test
    void SaveAndFindUser(){
        UserEntity user = new UserEntity();
        user.setRole(UserRole.Client);

        UserEntity saved = userJpaRepository.save(user);
        assertNotNull(saved.getId());

        Optional<UserEntity> found = userJpaRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(UserRole.Client, found.get().getRole());
        assertFalse(found.get().isRemoved());
        assertNotNull(found.get().getCreatedAt());
        assertNotNull(found.get().getUpdatedAt());


    }


}
