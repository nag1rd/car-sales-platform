package ru.nagirniy.storage.api.dto;

import ru.nagirniy.storage.domain.BuildOrderStatus;

import java.time.Instant;
import java.util.UUID;

public record BuildOrderResponseDto(
        UUID id,
        UUID sourceOrderId,
        String sourceOrderType,
        UUID carId,
        UUID carModelId,
        String requiredComponentIds,
        UUID warehouseAdminId,
        BuildOrderStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
