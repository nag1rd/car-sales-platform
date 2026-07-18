package ru.nagirniy.storage.api.mapper;

import org.springframework.stereotype.Component;
import ru.nagirniy.storage.api.dto.BuildOrderResponseDto;
import ru.nagirniy.storage.persistence.entity.BuildOrderEntity;

@Component
public class BuildOrderMapper {

    public BuildOrderResponseDto toDto(BuildOrderEntity entity) {
        return new BuildOrderResponseDto(
                entity.getId(),
                entity.getSourceOrderId(),
                entity.getSourceOrderType(),
                entity.getCarId(),
                entity.getCarModelId(),
                entity.getRequiredComponentIds(),
                entity.getWarehouseAdminId(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
