package ru.nagirniy;

import org.junit.jupiter.api.Test;
import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.infrastructure.repository.InMemoryUserRepository;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InMemoryUserRepositoryTest {

    private User createUser(UUID id, UserRole role) {
        return new User(id, role);
    }

    @Test
    void saveAndFindByIdTest() {
        InMemoryUserRepository repo = new InMemoryUserRepository();

        User u = createUser(UUID.randomUUID(), UserRole.Client);
        repo.save(u);

        User found = repo.findById(u.getId());
        assertEquals(u.getId(), found.getId());
    }

    @Test
    void findAllByRoleTest() {
        InMemoryUserRepository repo = new InMemoryUserRepository();
        repo.save(createUser(UUID.randomUUID(), UserRole.Client));
        repo.save(createUser(UUID.randomUUID(), UserRole.Manager));
        repo.save(createUser(UUID.randomUUID(), UserRole.Manager));

        List<User> managers = repo.findAllByRole(UserRole.Manager);
        assertEquals(2, managers.size());
        assertTrue(managers.get(0).getRole().isManager());
        assertTrue(managers.get(1).getRole().isManager());
    }
}
