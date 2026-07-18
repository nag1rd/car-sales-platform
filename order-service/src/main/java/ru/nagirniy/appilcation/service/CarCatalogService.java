package ru.nagirniy.appilcation.service;

import ru.nagirniy.domain.entity.cars.Car;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.repository.CarRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CarCatalogService {
    private final CarRepository carRepository;

    public CarCatalogService(CarRepository carRepository){
        if (carRepository == null) {
            throw new DomainValidationException("carRepository can't be null");
        }
        this.carRepository = carRepository;
    }

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    public List<Car> getAvailableCars(){
        List<Car> result = new ArrayList<>();

        for (Car car : carRepository.findAll()){
            if (car.isAvailable()){
                result.add(car);
            }
        }
        return result;
    }

    public List<Car> findByBrand(String brand){
        List<Car> result = new ArrayList<>();

        for (Car car : carRepository.findAll()){
            if (Objects.equals(car.getBrand(), brand)){
                result.add(car);
            }
        }
        return result;
    }

    public List<Car> filterCars(
            Integer minPrice,
            Integer maxPrice,
            String brand,
            String model,
            String bodyType,
            String fuelType,
            Double minEnginePower,
            Double maxEnginePower,
            Double minEngineVolume,
            Double maxEngineVolume,
            String gearboxType,
            String driveType,
            String color) {

        return carRepository.findAll().stream()
                .filter(Car::isAvailable)

                .filter(car -> minPrice == null || car.getPrice() >= minPrice)
                .filter(car -> maxPrice == null || car.getPrice() <= maxPrice)

                .filter(car -> brand == null || car.getBrand().equalsIgnoreCase(brand))
                .filter(car -> model == null || car.getModel().equalsIgnoreCase(model))

                .filter(car -> bodyType == null || car.getBodyType().equalsIgnoreCase(bodyType))
                .filter(car -> fuelType == null || car.getFuelType().equalsIgnoreCase(fuelType))

                .filter(car -> minEnginePower == null || car.getEnginePower() >= minEnginePower)
                .filter(car -> maxEnginePower == null || car.getEnginePower() <= maxEnginePower)

                .filter(car -> minEngineVolume == null || car.getEngineVolume() >= minEngineVolume)
                .filter(car -> maxEngineVolume == null || car.getEngineVolume() <= maxEngineVolume)

                .filter(car -> gearboxType == null || car.getGearboxType().equalsIgnoreCase(gearboxType))
                .filter(car -> driveType == null || car.getDriveType().equalsIgnoreCase(driveType))

                .filter(car -> color == null || car.getColor().equalsIgnoreCase(color))

                .toList();
    }

}
