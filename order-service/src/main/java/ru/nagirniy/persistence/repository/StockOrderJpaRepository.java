package ru.nagirniy.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.persistence.entity.StockOrderEntity;

import java.util.List;
import java.util.UUID;

public interface StockOrderJpaRepository extends JpaRepository<StockOrderEntity, UUID> {
    List<StockOrderEntity> findAllByClientId(UUID clientId);
}
