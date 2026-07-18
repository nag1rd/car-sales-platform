package ru.nagirniy.api.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.nagirniy.api.dto.request.CarFilterRequestDto;
import ru.nagirniy.api.dto.response.CarResponseDto;
import ru.nagirniy.service.CarQueryService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping({"/api/cars", "/api/v1/cars"})
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
public class CarController {

    private final CarQueryService carQueryService;

    @GetMapping
    public List<CarResponseDto> getAllCars(CarFilterRequestDto filter) {
        return carQueryService.findAll(filter);
    }

    @GetMapping("/{id}")
    public CarResponseDto getCarById(@PathVariable UUID id) {
        return carQueryService.findById(id);
    }
}
