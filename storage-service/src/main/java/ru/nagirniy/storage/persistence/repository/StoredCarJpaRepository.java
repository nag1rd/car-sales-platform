package ru.nagirniy.storage.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.storage.persistence.entity.StoredCarEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StoredCarJpaRepository extends JpaRepository<StoredCarEntity, UUID> {
    List<StoredCarEntity> findAllByAvailableTrue();
    Optional<StoredCarEntity> findByIdAndAvailableTrue(UUID id);
}
