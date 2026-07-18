package ru.nagirniy.storage.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.storage.persistence.entity.OutboxEventEntity;

import java.util.List;
import java.util.UUID;

public interface OutboxEventJpaRepository extends JpaRepository<OutboxEventEntity, UUID> {
    List<OutboxEventEntity> findTop20ByPublishedFalseOrderByCreatedAtAsc();
}
