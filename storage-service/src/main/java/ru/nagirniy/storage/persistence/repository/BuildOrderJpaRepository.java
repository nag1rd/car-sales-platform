package ru.nagirniy.storage.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.storage.persistence.entity.BuildOrderEntity;

import java.util.UUID;

public interface BuildOrderJpaRepository extends JpaRepository<BuildOrderEntity, UUID> {
}
