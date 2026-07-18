package ru.nagirniy.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.persistence.entity.CarConfigurationOptionEntity;

import java.util.List;
import java.util.UUID;

public interface CarConfigurationOptionJpaRepository extends JpaRepository<CarConfigurationOptionEntity, UUID> {
    List<CarConfigurationOptionEntity> findAllByCarConfigurationId(UUID carConfigurationId);
}
