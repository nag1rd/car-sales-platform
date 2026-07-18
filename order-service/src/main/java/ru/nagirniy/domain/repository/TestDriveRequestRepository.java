package ru.nagirniy.domain.repository;

import ru.nagirniy.domain.entity.orders.TestDriveRequest;

import java.util.List;
import java.util.UUID;

public interface TestDriveRequestRepository {
    void save(TestDriveRequest request);
    TestDriveRequest findById(UUID id);
    List<TestDriveRequest> findAll();
    void deleteById(UUID id);
}
