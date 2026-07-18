package ru.nagirniy.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CreateStockOrderRequestDto {

    @NotNull
    private UUID managerId;

    @NotNull
    private UUID carId;
}
