package com.delivery.notification.event;

import java.time.Instant;
import java.util.UUID;

public record OrderAssignedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID orderId,
        Long courierId
) {
}
