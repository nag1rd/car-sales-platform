package ru.nagirniy.storage.messaging.event;

import java.util.List;
import java.util.UUID;

public record OrderSentForApprovalEvent(
        UUID eventId,
        UUID orderId,
        OrderType orderType,
        UUID carId,
        UUID carModelId,
        List<UUID> componentOptionIds,
        String traceId
) {
}
