package ru.nagirniy.storage.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.storage.persistence.entity.ProcessedEventEntity;

import java.util.UUID;

public interface ProcessedEventJpaRepository extends JpaRepository<ProcessedEventEntity, UUID> {
}
