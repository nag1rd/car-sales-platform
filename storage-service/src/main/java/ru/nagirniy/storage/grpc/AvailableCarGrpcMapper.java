package ru.nagirniy.storage.grpc;

import org.springframework.stereotype.Component;
import ru.nagirniy.grpc.cars.AvailableCarMessage;
import ru.nagirniy.storage.persistence.entity.StoredCarEntity;

@Component
public class AvailableCarGrpcMapper {

    public AvailableCarMessage toMessage(StoredCarEntity entity) {
        return AvailableCarMessage.newBuilder()
                .setId(entity.getId().toString())
                .setBrand(entity.getBrand())
                .setModel(entity.getModel())
                .setStatus("Available")
                .setBodyType(entity.getBodyType())
                .setFuelType(entity.getFuelType())
                .setEnginePower(entity.getEnginePower())
                .setEngineVolume(entity.getEngineVolume())
                .setGearboxType(entity.getGearboxType())
                .setDriveType(entity.getDriveType())
                .setColor(entity.getColor())
                .setPrice(entity.getPrice())
                .build();
    }
}
