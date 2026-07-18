package ru.nagirniy.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.nagirniy.persistence.entity.TestDriveRequestEntity;

import java.util.UUID;

public interface TestDriveRequestJpaRepository extends JpaRepository<TestDriveRequestEntity, UUID> {
}
