package ru.nagirniy.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.nagirniy.api.dto.request.CreateCustomOrderRequestDto;
import ru.nagirniy.api.dto.response.CustomOrderResponseDto;
import ru.nagirniy.api.mapper.CustomOrderMapper;
import ru.nagirniy.persistence.entity.CustomOrderEntity;
import ru.nagirniy.service.CustomOrderService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/custom-orders")
@RequiredArgsConstructor
public class CustomOrderController {

    private final CustomOrderService customOrderService;
    private final CustomOrderMapper customOrderMapper;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public CustomOrderResponseDto create(@Valid @RequestBody CreateCustomOrderRequestDto request) {
        CustomOrderEntity entity = customOrderService.create(request);
        return customOrderMapper.toDto(entity);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public List<CustomOrderResponseDto> getAll() {
        return customOrderService.findAllVisibleForCurrentUser()
                .stream()
                .map(customOrderMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@customOrderSecurityService.canAccessOrder(#id)")
    public CustomOrderResponseDto getById(@PathVariable UUID id) {
        CustomOrderEntity entity = customOrderService.findByIdVisibleForCurrentUser(id);
        return customOrderMapper.toDto(entity);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("@customOrderSecurityService.canAccessOrder(#id)")
    public CustomOrderResponseDto cancel(@PathVariable UUID id) {
        CustomOrderEntity entity = customOrderService.cancel(id);
        return customOrderMapper.toDto(entity);
    }

    @PatchMapping("/{id}/pay")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public CustomOrderResponseDto pay(@PathVariable UUID id) {
        CustomOrderEntity entity = customOrderService.markPaid(id);
        return customOrderMapper.toDto(entity);
    }
}
