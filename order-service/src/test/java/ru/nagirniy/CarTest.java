package ru.nagirniy;

import org.junit.jupiter.api.Test;
import ru.nagirniy.domain.entity.cars.Car;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CarTest {

    private Car CreateCar() {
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
    public void checkStatus(){
        Car car = CreateCar();
        assertTrue(car.isAvailable());
    }

    @Test
    public void reserveStatus(){
        Car car = CreateCar();
        car.reserve();
        assertFalse(car.isAvailable());
    }

    @Test
    public void checkMarkSold(){
        Car car = CreateCar();
        car.reserve();
        car.markSold();
        assertFalse(car.isAvailable());
    }
}
