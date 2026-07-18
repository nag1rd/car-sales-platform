package ru.nagirniy.storage.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.storage.persistence.entity.PartStockEntity;

import java.util.UUID;

public interface PartStockJpaRepository extends JpaRepository<PartStockEntity, UUID> {
}
