package ru.nagirniy.appilcation.service;

import ru.nagirniy.domain.entity.cars.Car;
import ru.nagirniy.domain.entity.orders.CustomOrder;
import ru.nagirniy.domain.entity.orders.StockOrder;
import ru.nagirniy.domain.entity.orders.TestDriveRequest;
import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.repository.*;

import java.util.List;
import java.util.UUID;

public class SystemAdminService {

    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final StockOrderRepository stockOrderRepository;
    private final CustomOrderRepository customOrderRepository;
    private final TestDriveRequestRepository testDriveRequestRepository;

    public SystemAdminService(UserRepository userRepository, CarRepository carRepository, StockOrderRepository stockOrderRepository,
                              CustomOrderRepository customOrderRepository, TestDriveRequestRepository testDriveRequestRepository) {
        if (userRepository == null || carRepository == null || stockOrderRepository == null || customOrderRepository == null
                || testDriveRequestRepository == null) {
            throw new DomainValidationException("repositories can't be null");
        }

        this.userRepository = userRepository;
        this.carRepository = carRepository;
        this.stockOrderRepository = stockOrderRepository;
        this.customOrderRepository = customOrderRepository;
        this.testDriveRequestRepository = testDriveRequestRepository;
    }

    public void saveUser(UUID adminId, User user) {
        checkSystemAdmin(adminId);

        if (user == null) {
            throw new DomainValidationException("user can't be null");
        }

        userRepository.save(user);
    }

    public User findUserById(UUID adminId, UUID userId) {
        checkSystemAdmin(adminId);

        if (userId == null) {
            throw new DomainValidationException("userId can't be null");
        }

        return userRepository.findById(userId);
    }

    public List<User> findAllUsers(UUID adminId) {
        checkSystemAdmin(adminId);
        return userRepository.findAll();
    }

    public void saveCar(UUID adminId, Car car) {
        checkSystemAdmin(adminId);

        if (car == null) {
            throw new DomainValidationException("car can't be null");
        }

        carRepository.save(car);
    }

    public List<Car> findAllCars(UUID adminId) {
        checkSystemAdmin(adminId);
        return carRepository.findAll();
    }

    public void deleteCar(UUID adminId, UUID carId) {
        checkSystemAdmin(adminId);
        carRepository.deleteById(carId);
    }

    public List<StockOrder> findAllStockOrders(UUID adminId) {
        checkSystemAdmin(adminId);
        return stockOrderRepository.findAll();
    }

    public List<CustomOrder> findAllCustomOrders(UUID adminId) {
        checkSystemAdmin(adminId);
        return customOrderRepository.findAll();
    }

    public List<TestDriveRequest> findAllTestDriveRequests(UUID adminId) {
        checkSystemAdmin(adminId);
        return testDriveRequestRepository.findAll();
    }

    private void checkSystemAdmin(UUID userId) {
        User user = userRepository.findById(userId);
        if (user.getRole() != UserRole.SystemAdmin) {
            throw new DomainValidationException("user is not system admin");
        }
    }
}