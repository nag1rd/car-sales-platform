package ru.nagirniy.messaging.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.nagirniy.messaging.config.RabbitMessagingConfig;
import ru.nagirniy.messaging.event.OrderApprovedEvent;
import ru.nagirniy.messaging.event.OrderRejectedEvent;
import ru.nagirniy.messaging.event.OrderType;
import ru.nagirniy.persistence.entity.ProcessedEventEntity;
import ru.nagirniy.persistence.repository.ProcessedEventJpaRepository;
import ru.nagirniy.service.CustomOrderService;
import ru.nagirniy.service.StockOrderService;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class StorageApprovalEventListener {

    private final ObjectMapper objectMapper;
    private final ProcessedEventJpaRepository processedEventJpaRepository;
    private final StockOrderService stockOrderService;
    private final CustomOrderService customOrderService;

    @RabbitListener(queues = RabbitMessagingConfig.ORDER_APPROVED_QUEUE)
    @Transactional
    public void handleApproved(String payload) {
        OrderApprovedEvent event = readApproved(payload);
        if (processedEventJpaRepository.existsById(event.eventId())) {
            return;
        }

        if (event.orderType() == OrderType.STOCK_ORDER) {
            stockOrderService.handleStorageApproved(event.orderId());
        } else {
            customOrderService.handleStorageApproved(event.orderId());
        }

        saveProcessed(event.eventId());
    }

    @RabbitListener(queues = RabbitMessagingConfig.ORDER_REJECTED_QUEUE)
    @Transactional
    public void handleRejected(String payload) {
        OrderRejectedEvent event = readRejected(payload);
        if (processedEventJpaRepository.existsById(event.eventId())) {
            return;
        }

        if (event.orderType() == OrderType.STOCK_ORDER) {
            stockOrderService.handleStorageRejected(event.orderId());
        } else {
            customOrderService.handleStorageRejected(event.orderId());
        }

        saveProcessed(event.eventId());
    }

    private void saveProcessed(java.util.UUID eventId) {
        ProcessedEventEntity processed = new ProcessedEventEntity();
        processed.setId(eventId);
        processed.setProcessedAt(Instant.now());
        processedEventJpaRepository.save(processed);
    }

    private OrderApprovedEvent readApproved(String payload) {
        try {
            return objectMapper.readValue(payload, OrderApprovedEvent.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to parse approved event", exception);
        }
    }

    private OrderRejectedEvent readRejected(String payload) {
        try {
            return objectMapper.readValue(payload, OrderRejectedEvent.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to parse rejected event", exception);
        }
    }
}
