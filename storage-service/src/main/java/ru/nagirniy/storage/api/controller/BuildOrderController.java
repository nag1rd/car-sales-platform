package ru.nagirniy.storage.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.nagirniy.storage.api.dto.BuildOrderRequestDto;
import ru.nagirniy.storage.api.dto.BuildOrderResponseDto;
import ru.nagirniy.storage.api.mapper.BuildOrderMapper;
import ru.nagirniy.storage.persistence.entity.BuildOrderEntity;
import ru.nagirniy.storage.service.BuildOrderService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/build-orders")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
public class BuildOrderController {

    private final BuildOrderService buildOrderService;
    private final BuildOrderMapper buildOrderMapper;

    @PostMapping
    public BuildOrderResponseDto create(@Valid @RequestBody BuildOrderRequestDto request) {
        BuildOrderEntity entity = buildOrderService.create(request);
        return buildOrderMapper.toDto(entity);
    }

    @GetMapping
    public List<BuildOrderResponseDto> getAll() {
        return buildOrderService.findAll().stream().map(buildOrderMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public BuildOrderResponseDto getById(@PathVariable UUID id) {
        return buildOrderMapper.toDto(buildOrderService.findById(id));
    }

    @PutMapping("/{id}")
    public BuildOrderResponseDto update(@PathVariable UUID id, @Valid @RequestBody BuildOrderRequestDto request) {
        return buildOrderMapper.toDto(buildOrderService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        buildOrderService.delete(id);
    }
}
