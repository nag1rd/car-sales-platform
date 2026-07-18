package ru.nagirniy;

import org.junit.jupiter.api.Test;
import ru.nagirniy.appilcation.service.CarCatalogService;
import ru.nagirniy.domain.entity.cars.Car;
import ru.nagirniy.domain.repository.CarRepository;
import ru.nagirniy.infrastructure.repository.InMemoryCarRepository;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CarCatalogServiceTest {
    private InMemoryCarRepository carRepository;
    private CarCatalogService service;

    private Car createBmwBlack() {
        return new Car(
                UUID.randomUUID(),
                "BMW",
                "320i",
                3_000_000,
                "Sedan",
                "Petrol",
                184,
                2.0,
                "Automatic",
                "Rear",
                "Black"
        );
    }

    private Car createAudiWhite() {
        return new Car(
                UUID.randomUUID(),
                "Audi",
                "A4",
                3_500_000,
                "Sedan",
                "Petrol",
                190,
                2.0,
                "Automatic",
                "Front",
                "White"
        );
    }

    @Test
    void filterByBrandTest() {
        carRepository = new InMemoryCarRepository();
        service = new CarCatalogService(carRepository);
        Car bmw = createBmwBlack();
        Car audi = createAudiWhite();
        carRepository.save(bmw);
        carRepository.save(audi);

        List<Car> result = service.filterCars(
                null,
                null,
                "BMW",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );

        assertEquals(1, result.size());
        assertEquals("BMW", result.get(0).getBrand());
    }


}
