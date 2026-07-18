package ru.nagirniy.storage.messaging.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.nagirniy.storage.persistence.entity.OutboxEventEntity;
import ru.nagirniy.storage.persistence.repository.OutboxEventJpaRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxEventService {

    private final OutboxEventJpaRepository outboxEventJpaRepository;
    private final ObjectMapper objectMapper;

    public void saveEvent(String eventType, String aggregateType, UUID aggregateId, String traceId, Object payload) {
        OutboxEventEntity event = new OutboxEventEntity();
        event.setEventType(eventType);
        event.setAggregateType(aggregateType);
        event.setAggregateId(aggregateId);
        event.setTraceId(traceId);
        event.setPayload(writePayload(payload));
        event.setPublished(false);
        outboxEventJpaRepository.save(event);
    }

    private String writePayload(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize payload", exception);
        }
    }
}
