package ru.nagirniy.api.dto.response;


import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class StockOrderResponseDto {
    private UUID id;
    private UUID clientId;
    private UUID managerId;
    private UUID carId;
    private String status;
}
