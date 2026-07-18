package ru.nagirniy.api.mapper;

import org.springframework.stereotype.Component;
import ru.nagirniy.api.dto.response.StockOrderResponseDto;
import ru.nagirniy.persistence.entity.StockOrderEntity;

@Component
public class StockOrderMapper {

    public StockOrderResponseDto toDto(StockOrderEntity entity) {
        StockOrderResponseDto dto = new StockOrderResponseDto();
        dto.setId(entity.getId());
        dto.setClientId(entity.getClientId());
        dto.setManagerId(entity.getManagerId());
        dto.setCarId(entity.getCarId());
        dto.setStatus(entity.getStatus().name());
        return dto;
    }
}
