package ru.nagirniy.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class TestDriveRequestResponseDto {
    private UUID id;
    private UUID clientId;
    private UUID carId;
    private LocalDateTime startAt;
}
