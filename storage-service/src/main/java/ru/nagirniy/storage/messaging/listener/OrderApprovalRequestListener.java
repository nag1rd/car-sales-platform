package ru.nagirniy.storage.messaging.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.nagirniy.storage.domain.BuildOrderStatus;
import ru.nagirniy.storage.messaging.config.RabbitMessagingConfig;
import ru.nagirniy.storage.messaging.event.OrderApprovedEvent;
import ru.nagirniy.storage.messaging.event.OrderRejectedEvent;
import ru.nagirniy.storage.messaging.event.OrderSentForApprovalEvent;
import ru.nagirniy.storage.messaging.event.OrderType;
import ru.nagirniy.storage.messaging.outbox.OutboxEventService;
import ru.nagirniy.storage.persistence.entity.BuildOrderEntity;
import ru.nagirniy.storage.persistence.entity.PartStockEntity;
import ru.nagirniy.storage.persistence.entity.ProcessedEventEntity;
import ru.nagirniy.storage.persistence.entity.StoredCarEntity;
import ru.nagirniy.storage.persistence.repository.BuildOrderJpaRepository;
import ru.nagirniy.storage.persistence.repository.PartStockJpaRepository;
import ru.nagirniy.storage.persistence.repository.ProcessedEventJpaRepository;
import ru.nagirniy.storage.persistence.repository.StoredCarJpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrderApprovalRequestListener {

    private final ObjectMapper objectMapper;
    private final BuildOrderJpaRepository buildOrderJpaRepository;
    private final StoredCarJpaRepository storedCarJpaRepository;
    private final PartStockJpaRepository partStockJpaRepository;
    private final ProcessedEventJpaRepository processedEventJpaRepository;
    private final OutboxEventService outboxEventService;

    @RabbitListener(queues = RabbitMessagingConfig.STORAGE_APPROVAL_QUEUE)
    @Transactional
    public void handle(String payload) {
        OrderSentForApprovalEvent event = readEvent(payload);
        if (processedEventJpaRepository.existsById(event.eventId())) {
            return;
        }

        BuildOrderEntity buildOrder = new BuildOrderEntity();
        buildOrder.setSourceOrderId(event.orderId());
        buildOrder.setSourceOrderType(event.orderType().name());
        buildOrder.setCarId(event.carId());
        buildOrder.setCarModelId(event.carModelId());
        buildOrder.setRequiredComponentIds(joinIds(event.componentOptionIds()));
        buildOrder.setStatus(BuildOrderStatus.CREATED);
        buildOrder = buildOrderJpaRepository.save(buildOrder);

        boolean success = event.orderType() == OrderType.STOCK_ORDER
                ? reserveStoredCar(event.carId())
                : reserveParts(event.componentOptionIds());

        if (success) {
            buildOrder.setStatus(BuildOrderStatus.ASSEMBLED);
            outboxEventService.saveEvent(
                    "OrderApproved",
                    "BuildOrder",
                    buildOrder.getId(),
                    event.traceId(),
                    new OrderApprovedEvent(UUID.randomUUID(), event.orderId(), event.orderType(), event.traceId())
            );
        } else {
            buildOrder.setStatus(BuildOrderStatus.FAIL);
            outboxEventService.saveEvent(
                    "OrderRejected",
                    "BuildOrder",
                    buildOrder.getId(),
                    event.traceId(),
                    new OrderRejectedEvent(UUID.randomUUID(), event.orderId(), event.orderType(), event.traceId(), "Warehouse cannot fulfill order")
            );
        }

        buildOrderJpaRepository.save(buildOrder);

        ProcessedEventEntity processed = new ProcessedEventEntity();
        processed.setId(event.eventId());
        processed.setProcessedAt(Instant.now());
        processedEventJpaRepository.save(processed);
    }

    private boolean reserveStoredCar(UUID carId) {
        if (carId == null) {
            return false;
        }
        StoredCarEntity car = storedCarJpaRepository.findById(carId).orElse(null);
        if (car == null || !car.isAvailable()) {
            return false;
        }
        car.setAvailable(false);
        storedCarJpaRepository.save(car);
        return true;
    }

    private boolean reserveParts(List<UUID> componentIds) {
        for (UUID componentId : componentIds) {
            PartStockEntity stock = partStockJpaRepository.findById(componentId).orElse(null);
            if (stock == null || stock.getQuantity() <= 0) {
                return false;
            }
        }

        for (UUID componentId : componentIds) {
            PartStockEntity stock = partStockJpaRepository.findById(componentId).orElseThrow();
            stock.setQuantity(stock.getQuantity() - 1);
            partStockJpaRepository.save(stock);
        }
        return true;
    }

    private String joinIds(List<UUID> ids) {
        return ids == null || ids.isEmpty() ? null : ids.stream().map(UUID::toString).reduce((a, b) -> a + "," + b).orElse(null);
    }

    private OrderSentForApprovalEvent readEvent(String payload) {
        try {
            return objectMapper.readValue(payload, OrderSentForApprovalEvent.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to parse approval event", exception);
        }
    }
}
