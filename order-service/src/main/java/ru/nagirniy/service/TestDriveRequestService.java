package ru.nagirniy.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.nagirniy.api.dto.request.CreateTestDriveRequestDto;
import ru.nagirniy.persistence.entity.TestDriveRequestEntity;
import ru.nagirniy.persistence.repository.TestDriveRequestJpaRepository;
import ru.nagirniy.security.service.CurrentUserPersistenceService;
import ru.nagirniy.security.service.CurrentUserService;

@Service
@RequiredArgsConstructor
public class TestDriveRequestService {

    private final TestDriveRequestJpaRepository testDriveRequestJpaRepository;
    private final CurrentUserService currentUserService;
    private final CurrentUserPersistenceService currentUserPersistenceService;

    public TestDriveRequestEntity create(CreateTestDriveRequestDto request) {
        currentUserPersistenceService.ensureCurrentUserExists();

        TestDriveRequestEntity entity = new TestDriveRequestEntity();
        entity.setClientId(currentUserService.getCurrentUserId());
        entity.setCarId(request.getCarId());
        entity.setStartAt(request.getStartAt());
        return testDriveRequestJpaRepository.save(entity);
    }
}
