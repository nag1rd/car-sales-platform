package ru.nagirniy.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.persistence.entity.ComponentOptionEntity;

import java.util.UUID;

public interface ComponentOptionJpaRepository extends JpaRepository<ComponentOptionEntity, UUID> {
}
