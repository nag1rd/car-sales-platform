package ru.nagirniy.appilcation.service;

import ru.nagirniy.domain.entity.cars.Car;
import ru.nagirniy.domain.entity.orders.TestDriveRequest;
import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.repository.CarRepository;
import ru.nagirniy.domain.repository.TestDriveRequestRepository;
import ru.nagirniy.domain.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.UUID;

public class TestDriveService {
    private final TestDriveRequestRepository testDriveRequestRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;

    public TestDriveService(TestDriveRequestRepository testDriveRequestRepository, UserRepository userRepository, CarRepository carRepository){
        if (testDriveRequestRepository == null) throw new DomainValidationException("testDriveRequestRepository can't be null");

        if (userRepository == null) throw new DomainValidationException("userRepository can't be null");

        if (carRepository == null) throw new DomainValidationException("carRepository can't be null");

        this.testDriveRequestRepository = testDriveRequestRepository;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
    }

    public TestDriveRequest createRequest(UUID clientId, UUID carId, LocalDateTime startAt){
        if (clientId == null) throw new DomainValidationException("clientId can't be null");
        if (carId == null) throw new DomainValidationException("carId can't be null");
        if (startAt == null) throw new DomainValidationException("startAt can't be null");

        User client = userRepository.findById(clientId);
        if (!client.getRole().isClient()) {
            throw new DomainValidationException("user is not a client");
        }

        Car car = carRepository.findById(carId);
        if (car == null) {
            throw new DomainValidationException("car not found");
        }

        TestDriveRequest request = new TestDriveRequest(UUID.randomUUID(), clientId, carId, startAt);

        testDriveRequestRepository.save(request);
        return request;
    }


}
