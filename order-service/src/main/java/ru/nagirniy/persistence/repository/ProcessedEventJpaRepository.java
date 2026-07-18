package ru.nagirniy.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.persistence.entity.ProcessedEventEntity;

import java.util.UUID;

public interface ProcessedEventJpaRepository extends JpaRepository<ProcessedEventEntity, UUID> {
}
