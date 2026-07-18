package ru.nagirniy.infrastructure.repository;

import ru.nagirniy.domain.entity.cars.Car;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.exceptions.EntityNotFoundException;
import ru.nagirniy.domain.repository.CarRepository;

import java.util.ArrayList;
import java.util.HashMap;

import java.util.List;
import java.util.UUID;

public class InMemoryCarRepository implements CarRepository {
    private final HashMap<UUID, Car> garage = new HashMap<>();

    @Override
    public void save(Car car) {
        if (car == null){
            throw new DomainValidationException("car can't be null");
        }
        garage.put(car.getId(), car);
    }

    @Override
    public Car findById(UUID id) {
        Car car = garage.get(id);
        if (car == null) {
            throw new EntityNotFoundException("no car for id: " + id);
        }
        return car;
    }

    @Override
    public void deleteById(UUID id) {
        garage.remove(id);
    }

    @Override
    public List<Car> findAll() {
        return new ArrayList<>(garage.values());
    }
}
