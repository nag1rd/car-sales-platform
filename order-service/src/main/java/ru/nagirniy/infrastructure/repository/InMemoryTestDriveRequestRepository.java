package ru.nagirniy.infrastructure.repository;

import ru.nagirniy.domain.entity.orders.TestDriveRequest;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.exceptions.EntityNotFoundException;
import ru.nagirniy.domain.repository.TestDriveRequestRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class InMemoryTestDriveRequestRepository implements TestDriveRequestRepository {
    private final HashMap<UUID, TestDriveRequest> requests = new HashMap<>();

    @Override
    public void save(TestDriveRequest request) {
        if (request == null) {
            throw new DomainValidationException("request can't be null");
        }
        requests.put(request.getId(), request);
    }

    @Override
    public TestDriveRequest findById(UUID id) {
        TestDriveRequest request = requests.get(id);
        if (request == null) {
            throw new EntityNotFoundException("no test drive request for id: " + id);
        }
        return request;
    }

    @Override
    public List<TestDriveRequest> findAll() {
        return new ArrayList<>(requests.values());
    }

    @Override
    public void deleteById(UUID id) {
        if (!requests.containsKey(id)) {
            throw new EntityNotFoundException("no test drive request for id: " + id);
        }
        requests.remove(id);
    }
}
