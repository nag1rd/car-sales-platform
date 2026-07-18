package ru.nagirniy.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class CreateCustomOrderRequestDto {

    @NotNull
    private UUID managerId;

    @NotNull
    private UUID carModelId;

    @Valid
    @NotEmpty
    private List<CreateCarConfigurationOptionRequestDto> options;
}
