package ru.nagirniy.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.persistence.entity.CustomOrderEntity;

import java.util.List;
import java.util.UUID;

public interface CustomOrderJpaRepository extends JpaRepository<CustomOrderEntity, UUID> {
    List<CustomOrderEntity> findAllByClientId(UUID clientId);
}
