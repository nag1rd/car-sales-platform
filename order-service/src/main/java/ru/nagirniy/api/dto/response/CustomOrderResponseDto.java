package ru.nagirniy.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CustomOrderResponseDto {
    private UUID id;
    private UUID clientId;
    private UUID managerId;
    private UUID carConfigurationId;
    private String status;
}
