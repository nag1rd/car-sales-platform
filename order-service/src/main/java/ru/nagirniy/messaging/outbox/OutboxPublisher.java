package ru.nagirniy.messaging.outbox;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.nagirniy.messaging.config.RabbitMessagingConfig;
import ru.nagirniy.persistence.entity.OutboxEventEntity;
import ru.nagirniy.persistence.repository.OutboxEventJpaRepository;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxEventJpaRepository outboxEventJpaRepository;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEventEntity> events = outboxEventJpaRepository.findTop20ByPublishedFalseOrderByCreatedAtAsc();
        for (OutboxEventEntity event : events) {
            rabbitTemplate.convertAndSend(resolveExchange(event), resolveRoutingKey(event), event.getPayload());
            event.setPublished(true);
            event.setPublishedAt(Instant.now());
        }
    }

    private String resolveExchange(OutboxEventEntity event) {
        return switch (event.getEventType()) {
            case "OrderSentForApproval" -> RabbitMessagingConfig.ORDERS_EXCHANGE;
            default -> throw new IllegalStateException("Unknown event type: " + event.getEventType());
        };
    }

    private String resolveRoutingKey(OutboxEventEntity event) {
        return switch (event.getEventType()) {
            case "OrderSentForApproval" -> RabbitMessagingConfig.ORDER_SENT_FOR_APPROVAL_KEY;
            default -> throw new IllegalStateException("Unknown event type: " + event.getEventType());
        };
    }
}
