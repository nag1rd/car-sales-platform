package ru.nagirniy.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.persistence.entity.CarModelEntity;

import java.util.UUID;

public interface CarModelJpaRepository extends JpaRepository<CarModelEntity, UUID> {
}
