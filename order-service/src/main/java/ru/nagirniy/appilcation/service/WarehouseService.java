package ru.nagirniy.appilcation.service;

import ru.nagirniy.domain.entity.cars.Car;
import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.repository.CarRepository;
import ru.nagirniy.domain.repository.UserRepository;

import java.util.List;
import java.util.UUID;

public class WarehouseService {

    private final CarRepository carRepository;
    private final UserRepository userRepository;

    public WarehouseService(CarRepository carRepository, UserRepository userRepository) {
        if (carRepository == null) {
            throw new DomainValidationException("carRepository can't be null");
        }
        if (userRepository == null) {
            throw new DomainValidationException("userRepository can't be null");
        }

        this.carRepository = carRepository;
        this.userRepository = userRepository;
    }

    public void saveCar(UUID warehouseAdminId, Car car) {
        checkWarehouseAdmin(warehouseAdminId);

        if (car == null) {
            throw new DomainValidationException("car can't be null");
        }

        carRepository.save(car);
    }

    public Car findCarById(UUID warehouseAdminId, UUID carId) {
        checkWarehouseAdmin(warehouseAdminId);

        if (carId == null) {
            throw new DomainValidationException("carId can't be null");
        }

        return carRepository.findById(carId);
    }

    public List<Car> findAllCars(UUID warehouseAdminId) {
        checkWarehouseAdmin(warehouseAdminId);
        return carRepository.findAll();
    }

    public void deleteCar(UUID warehouseAdminId, UUID carId) {
        checkWarehouseAdmin(warehouseAdminId);

        if (carId == null) {
            throw new DomainValidationException("carId can't be null");
        }

        carRepository.deleteById(carId);
    }



    private void checkWarehouseAdmin(UUID userId) {
        User user = userRepository.findById(userId);
        if (user.getRole() != UserRole.WarehouseAdmin) {
            throw new DomainValidationException("user is not warehouse admin");
        }
    }
}