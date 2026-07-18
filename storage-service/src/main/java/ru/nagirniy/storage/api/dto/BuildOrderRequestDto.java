package ru.nagirniy.storage.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record BuildOrderRequestDto(
        @NotNull UUID sourceOrderId,
        @NotBlank String sourceOrderType,
        UUID carId,
        UUID carModelId,
        String requiredComponentIds,
        UUID warehouseAdminId,
        @NotBlank String status
) {
}
