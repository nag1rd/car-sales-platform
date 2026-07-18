package ru.nagirniy.domain.repository;

import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.entity.valueObjects.UserRole;

import java.util.List;
import java.util.UUID;

public interface UserRepository {

    public void save(User user);

    public User findById(UUID id);

    public List<User> findAll();

    public List<User> findAllByRole(UserRole role);
}
