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
import ru.nagirniy.api.dto.request.CreateStockOrderRequestDto;
import ru.nagirniy.api.dto.response.StockOrderResponseDto;
import ru.nagirniy.api.mapper.StockOrderMapper;
import ru.nagirniy.persistence.entity.StockOrderEntity;
import ru.nagirniy.service.StockOrderService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/stock-orders")
@RequiredArgsConstructor
public class StockOrderController {

    private final StockOrderService stockOrderService;
    private final StockOrderMapper stockOrderMapper;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public StockOrderResponseDto create(@Valid @RequestBody CreateStockOrderRequestDto request) {
        StockOrderEntity entity = stockOrderService.create(request);
        return stockOrderMapper.toDto(entity);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public List<StockOrderResponseDto> getAll() {
        return stockOrderService.findAllVisibleForCurrentUser()
                .stream()
                .map(stockOrderMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@stockOrderSecurityService.canAccessOrder(#id)")
    public StockOrderResponseDto getById(@PathVariable UUID id) {
        StockOrderEntity entity = stockOrderService.findByIdVisibleForCurrentUser(id);
        return stockOrderMapper.toDto(entity);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("@stockOrderSecurityService.canAccessOrder(#id)")
    public StockOrderResponseDto cancel(@PathVariable UUID id) {
        StockOrderEntity entity = stockOrderService.cancel(id);
        return stockOrderMapper.toDto(entity);
    }

    @PatchMapping("/{id}/pay")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public StockOrderResponseDto pay(@PathVariable UUID id) {
        StockOrderEntity entity = stockOrderService.markPaid(id);
        return stockOrderMapper.toDto(entity);
    }
}
