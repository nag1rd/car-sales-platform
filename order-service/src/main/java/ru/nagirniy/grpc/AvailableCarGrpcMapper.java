package ru.nagirniy.grpc;

import org.springframework.stereotype.Component;
import ru.nagirniy.api.dto.response.CarResponseDto;
import ru.nagirniy.grpc.cars.AvailableCarMessage;

import java.util.UUID;

@Component
public class AvailableCarGrpcMapper {

    public CarResponseDto toDto(AvailableCarMessage message) {
        CarResponseDto dto = new CarResponseDto();
        dto.setId(UUID.fromString(message.getId()));
        dto.setBrand(message.getBrand());
        dto.setModel(message.getModel());
        dto.setStatus(message.getStatus());
        dto.setBodyType(message.getBodyType());
        dto.setFuelType(message.getFuelType());
        dto.setEnginePower(message.getEnginePower());
        dto.setEngineVolume(message.getEngineVolume());
        dto.setGearboxType(message.getGearboxType());
        dto.setDriveType(message.getDriveType());
        dto.setColor(message.getColor());
        dto.setPrice(message.getPrice());
        return dto;
    }
}
