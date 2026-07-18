package ru.nagirniy.domain.entity.users;

import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.domain.exceptions.DomainValidationException;

import java.util.UUID;

public class User {
    private final UUID id;
    private final UserRole role;

    public User(UUID id, UserRole role){
        if (id == null){
            throw new DomainValidationException("id can't be null");
        }
        if (role == null){
            throw new DomainValidationException("role can't be null");
        }

        this.id = id;
        this.role = role;
    }

    public UUID getId(){
        return id;
    }

    public UserRole getRole(){
        return role;
    }

}
