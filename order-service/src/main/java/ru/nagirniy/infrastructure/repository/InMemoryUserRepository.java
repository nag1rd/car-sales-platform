package ru.nagirniy.infrastructure.repository;

import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.exceptions.EntityNotFoundException;
import ru.nagirniy.domain.repository.UserRepository;

import java.util.*;

public class InMemoryUserRepository implements UserRepository {
    private final HashMap<UUID, User> users = new LinkedHashMap<>();


    @Override
    public void save(User user) {
        if (user == null) {
            throw new DomainValidationException("user can't be null");
        }
        users.put(user.getId(), user);
    }

    @Override
    public User findById(UUID id) {
        User user = users.get(id);
        if (user == null){
            throw new EntityNotFoundException("no user for id: " + id);
        }
        return user;
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    @Override
    public List<User> findAllByRole(UserRole role) {
        if (role == null){
            throw new DomainValidationException("role can't be null");
        }

        List<User> result = new ArrayList<>();

        for (User user : users.values()){
            if (user.getRole() == role) {
                result.add(user);
            }
        }
        return result;
    }

}
