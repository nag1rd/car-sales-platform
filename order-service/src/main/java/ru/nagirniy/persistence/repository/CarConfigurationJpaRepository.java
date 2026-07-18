package ru.nagirniy.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.persistence.entity.CarConfigurationEntity;

import java.util.UUID;

public interface CarConfigurationJpaRepository extends JpaRepository<CarConfigurationEntity, UUID> {
}
