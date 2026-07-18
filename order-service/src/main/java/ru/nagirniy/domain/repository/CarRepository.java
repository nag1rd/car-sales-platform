package ru.nagirniy.domain.repository;

import ru.nagirniy.domain.entity.cars.Car;

import java.util.List;
import java.util.UUID;

public interface CarRepository {
    public void save(Car car);
    public Car findById(UUID id);
    public void deleteById(UUID id);
    public List<Car> findAll();
}
