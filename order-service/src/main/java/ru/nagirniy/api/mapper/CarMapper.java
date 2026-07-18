package ru.nagirniy.api.mapper;

import org.springframework.stereotype.Component;
import ru.nagirniy.api.dto.response.CarResponseDto;
import ru.nagirniy.persistence.entity.CarEntity;

@Component
public class CarMapper {

    public CarResponseDto toDto(CarEntity entity) {
        CarResponseDto dto = new CarResponseDto();
        dto.setId(entity.getId());
        dto.setBrand(entity.getBrand());
        dto.setModel(entity.getModel());
        dto.setStatus(entity.getStatus().name());
        dto.setBodyType(entity.getBodyType());
        dto.setFuelType(entity.getFuelType());
        dto.setEnginePower(entity.getEnginePower());
        dto.setEngineVolume(entity.getEngineVolume());
        dto.setGearboxType(entity.getGearboxType());
        dto.setDriveType(entity.getDriveType());
        dto.setColor(entity.getColor());
        dto.setPrice(entity.getPrice());
        return dto;
    }
}
