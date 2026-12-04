package com.delivery.notification.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID orderId,
        Long customerId,
        Long courierId,
        BigDecimal price
) {
}
