package ru.nagirniy.storage.messaging.event;

import java.util.UUID;

public record OrderRejectedEvent(
        UUID eventId,
        UUID orderId,
        OrderType orderType,
        String traceId,
        String reason
) {
}
