package ru.nagirniy.api.mapper;

import org.springframework.stereotype.Component;
import ru.nagirniy.api.dto.response.CustomOrderResponseDto;
import ru.nagirniy.persistence.entity.CustomOrderEntity;

@Component
public class CustomOrderMapper {

    public CustomOrderResponseDto toDto(CustomOrderEntity entity) {
        CustomOrderResponseDto dto = new CustomOrderResponseDto();
        dto.setId(entity.getId());
        dto.setClientId(entity.getClientId());
        dto.setManagerId(entity.getManagerId());
        dto.setCarConfigurationId(entity.getCarConfiguration().getId());
        dto.setStatus(entity.getStatus().name());
        return dto;
    }
}
