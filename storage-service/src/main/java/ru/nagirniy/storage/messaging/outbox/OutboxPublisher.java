package ru.nagirniy.storage.messaging.outbox;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.nagirniy.storage.messaging.config.RabbitMessagingConfig;
import ru.nagirniy.storage.persistence.entity.OutboxEventEntity;
import ru.nagirniy.storage.persistence.repository.OutboxEventJpaRepository;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxEventJpaRepository outboxEventJpaRepository;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void publishPendingEvents() {
        for (OutboxEventEntity event : outboxEventJpaRepository.findTop20ByPublishedFalseOrderByCreatedAtAsc()) {
            rabbitTemplate.convertAndSend(RabbitMessagingConfig.STORAGE_EXCHANGE, routingKey(event.getEventType()), event.getPayload());
            event.setPublished(true);
            event.setPublishedAt(Instant.now());
        }
    }

    private String routingKey(String eventType) {
        return switch (eventType) {
            case "OrderApproved" -> RabbitMessagingConfig.ORDER_APPROVED_KEY;
            case "OrderRejected" -> RabbitMessagingConfig.ORDER_REJECTED_KEY;
            default -> throw new IllegalStateException("Unknown event type: " + eventType);
        };
    }
}
