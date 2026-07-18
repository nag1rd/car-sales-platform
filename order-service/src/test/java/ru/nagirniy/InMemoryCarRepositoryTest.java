package ru.nagirniy;

import org.junit.jupiter.api.Test;
import ru.nagirniy.domain.entity.cars.Car;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.exceptions.EntityNotFoundException;
import ru.nagirniy.infrastructure.repository.InMemoryCarRepository;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class InMemoryCarRepositoryTest {

    public Car CreateCar() {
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
    void saveCarTest(){
        InMemoryCarRepository repo = new InMemoryCarRepository();
        Car car = CreateCar();

        repo.save(car);
        Car found = repo.findById(car.getId());

        assertEquals(car.getId(), found.getId());
    }

    @Test
    void findByIdTest(){
        InMemoryCarRepository repo = new InMemoryCarRepository();
        UUID id = UUID.randomUUID();

        assertThrows(EntityNotFoundException.class, () -> repo.findById(id));
    }

    @Test
    void deleteByIdTest(){
        InMemoryCarRepository repo = new InMemoryCarRepository();

        Car car = CreateCar();

        repo.save(car);
        repo.deleteById(car.getId());

        assertThrows(EntityNotFoundException.class, () -> repo.findById(car.getId()));
    }

    @Test
    void findAllTest(){
        InMemoryCarRepository repo = new InMemoryCarRepository();
        Car car1 = CreateCar();
        Car car2 = CreateCar();

        repo.save(car1);
        repo.save(car2);

        List<Car> cars = repo.findAll();

        assertEquals(cars.size(), 2);
    }

    @Test
    void saveNullCarTest() {
        InMemoryCarRepository repo = new InMemoryCarRepository();

        assertThrows(DomainValidationException.class, () -> repo.save(null));
    }
}
