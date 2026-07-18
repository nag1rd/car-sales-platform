package ru.nagirniy.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import ru.nagirniy.domain.entity.valueObjects.ComponentType;

import java.util.UUID;

@Getter
@Setter
public class CreateCarConfigurationOptionRequestDto {

    @NotNull
    private ComponentType componentType;

    @NotNull
    private UUID componentOptionId;
}
