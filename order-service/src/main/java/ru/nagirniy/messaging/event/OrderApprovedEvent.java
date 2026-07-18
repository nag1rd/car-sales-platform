package ru.nagirniy.messaging.event;

import java.util.UUID;

public record OrderApprovedEvent(
        UUID eventId,
        UUID orderId,
        OrderType orderType,
        String traceId
) {
}
