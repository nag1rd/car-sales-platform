package ru.nagirniy.api.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class CreateTestDriveRequestDto {
    
    @NotNull
    private UUID carId;

    @NotNull
    @Future
    private LocalDateTime startAt;
}
