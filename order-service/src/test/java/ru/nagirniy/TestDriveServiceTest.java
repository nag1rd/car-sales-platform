package ru.nagirniy;

import org.junit.jupiter.api.Test;
import ru.nagirniy.appilcation.service.TestDriveService;
import ru.nagirniy.domain.entity.cars.Car;
import ru.nagirniy.domain.entity.orders.TestDriveRequest;
import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.infrastructure.repository.InMemoryCarRepository;
import ru.nagirniy.infrastructure.repository.InMemoryTestDriveRequestRepository;
import ru.nagirniy.infrastructure.repository.InMemoryUserRepository;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestDriveServiceTest {

    private Car createCar() {
        return new Car(UUID.randomUUID(),
                "BMW",
                "320i",
                3500000,
                "sedan",
                "gasoline",
                184.0,
                2.0,
                "automatic",
                "rwd",
                "black"
        );
    }

    @Test
    void createRequest(){
        InMemoryTestDriveRequestRepository requestRepository = new InMemoryTestDriveRequestRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        InMemoryCarRepository carRepository = new InMemoryCarRepository();
        TestDriveService service = new TestDriveService(requestRepository, userRepository, carRepository);

        User client = new User(UUID.randomUUID(), UserRole.Client);

        Car car = createCar();
        LocalDateTime startAt = LocalDateTime.of(2026, 3, 11, 14, 30);

        userRepository.save(client);
        carRepository.save(car);

        TestDriveRequest request = service.createRequest(client.getId(), car.getId(), startAt);

        assertNotNull(request);
        assertEquals(client.getId(), request.getClientId());
        assertEquals(car.getId(), request.getCarId());
        assertEquals(startAt, request.getStartAt());
    }


}
