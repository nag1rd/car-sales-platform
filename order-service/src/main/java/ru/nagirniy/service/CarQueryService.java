package ru.nagirniy.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.nagirniy.api.dto.request.CarFilterRequestDto;
import ru.nagirniy.api.dto.response.CarResponseDto;
import ru.nagirniy.grpc.StorageCarsGrpcClient;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CarQueryService {

    private final StorageCarsGrpcClient storageCarsGrpcClient;

    public List<CarResponseDto> findAll(CarFilterRequestDto filter) {
        return storageCarsGrpcClient.findAllAvailableCars()
                .stream()
                .filter(car -> filter.getBrand() == null || car.getBrand().equalsIgnoreCase(filter.getBrand()))
                .filter(car -> filter.getModel() == null || car.getModel().equalsIgnoreCase(filter.getModel()))
                .filter(car -> filter.getBodyType() == null || car.getBodyType().equalsIgnoreCase(filter.getBodyType()))
                .filter(car -> filter.getFuelType() == null || car.getFuelType().equalsIgnoreCase(filter.getFuelType()))
                .filter(car -> filter.getGearboxType() == null || car.getGearboxType().equalsIgnoreCase(filter.getGearboxType()))
                .filter(car -> filter.getDriveType() == null || car.getDriveType().equalsIgnoreCase(filter.getDriveType()))
                .filter(car -> filter.getColor() == null || car.getColor().equalsIgnoreCase(filter.getColor()))
                .filter(car -> filter.getMinPrice() == null || car.getPrice() >= filter.getMinPrice())
                .filter(car -> filter.getMaxPrice() == null || car.getPrice() <= filter.getMaxPrice())
                .filter(car -> filter.getMinEnginePower() == null || car.getEnginePower() >= filter.getMinEnginePower())
                .filter(car -> filter.getMaxEnginePower() == null || car.getEnginePower() <= filter.getMaxEnginePower())
                .filter(car -> filter.getMinEngineVolume() == null || car.getEngineVolume() >= filter.getMinEngineVolume())
                .filter(car -> filter.getMaxEngineVolume() == null || car.getEngineVolume() <= filter.getMaxEngineVolume())
                .toList();
    }

    public CarResponseDto findById(UUID id) {
        return storageCarsGrpcClient.findAvailableCarById(id);
    }
}
