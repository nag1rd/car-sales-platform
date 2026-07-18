package ru.nagirniy.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.persistence.entity.UserEntity;

import java.util.UUID;

public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {
}
