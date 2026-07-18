package ru.nagirniy.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nagirniy.api.dto.request.CreateStockOrderRequestDto;
import ru.nagirniy.domain.entity.valueObjects.OrderStatus;
import ru.nagirniy.messaging.event.OrderSentForApprovalEvent;
import ru.nagirniy.messaging.event.OrderType;
import ru.nagirniy.messaging.outbox.OutboxEventService;
import ru.nagirniy.persistence.entity.StockOrderEntity;
import ru.nagirniy.persistence.repository.StockOrderJpaRepository;
import ru.nagirniy.security.service.CurrentUserPersistenceService;
import ru.nagirniy.security.service.CurrentUserService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockOrderService {

    private final StockOrderJpaRepository stockOrderJpaRepository;
    private final CurrentUserService currentUserService;
    private final CurrentUserPersistenceService currentUserPersistenceService;
    private final OutboxEventService outboxEventService;

    public StockOrderEntity create(CreateStockOrderRequestDto request) {
        currentUserPersistenceService.ensureCurrentUserExists();

        StockOrderEntity entity = new StockOrderEntity();
        entity.setClientId(currentUserService.getCurrentUserId());
        entity.setManagerId(request.getManagerId());
        entity.setCarId(request.getCarId());
        entity.setStatus(OrderStatus.Issued);
        return stockOrderJpaRepository.save(entity);
    }

    public List<StockOrderEntity> findAllVisibleForCurrentUser() {
        if (currentUserService.hasRole("ADMIN") || currentUserService.hasRole("MANAGER")) {
            return stockOrderJpaRepository.findAll();
        }

        return stockOrderJpaRepository.findAllByClientId(currentUserService.getCurrentUserId());
    }

    public StockOrderEntity findByIdVisibleForCurrentUser(UUID id) {
        StockOrderEntity order = stockOrderJpaRepository.findById(id).orElseThrow();

        if (currentUserService.hasRole("ADMIN") || currentUserService.hasRole("MANAGER")) {
            return order;
        }

        if (!order.getClientId().equals(currentUserService.getCurrentUserId())) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied");
        }

        return order;
    }

    public StockOrderEntity cancel(UUID id) {
        StockOrderEntity order = stockOrderJpaRepository.findById(id).orElseThrow();

        if (!currentUserService.hasRole("ADMIN") && !order.getClientId().equals(currentUserService.getCurrentUserId())) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied");
        }
        order.setStatus(OrderStatus.Canceled);
        return stockOrderJpaRepository.save(order);
    }

    @Transactional
    public StockOrderEntity markPaid(UUID id) {
        StockOrderEntity order = stockOrderJpaRepository.findById(id).orElseThrow();
        order.setStatus(OrderStatus.Paid);

        OrderSentForApprovalEvent event = new OrderSentForApprovalEvent(
                UUID.randomUUID(),
                order.getId(),
                OrderType.STOCK_ORDER,
                order.getCarId(),
                null,
                List.of(),
                UUID.randomUUID().toString()
        );

        outboxEventService.saveEvent("OrderSentForApproval", "StockOrder", order.getId(), event.traceId(), event);
        return stockOrderJpaRepository.save(order);
    }

    public void handleStorageApproved(UUID id) {
        StockOrderEntity order = stockOrderJpaRepository.findById(id).orElseThrow();
        order.setStatus(OrderStatus.ReadyForDelivery);
        stockOrderJpaRepository.save(order);
    }

    public void handleStorageRejected(UUID id) {
        StockOrderEntity order = stockOrderJpaRepository.findById(id).orElseThrow();
        order.setStatus(OrderStatus.Canceled);
        stockOrderJpaRepository.save(order);
    }
}
