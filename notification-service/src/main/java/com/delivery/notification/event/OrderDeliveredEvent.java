package com.delivery.notification.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderDeliveredEvent(
        UUID eventId,
        Instant occurredAt,
        UUID orderId,
        Long courierId,
        BigDecimal price,
        Instant deliveredAt
) {
}
