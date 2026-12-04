package com.delivery.order.event;

import com.delivery.order.entity.Order;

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
) implements OrderEvent {

    public static final String ROUTING_KEY = "order.delivered";

    public static OrderDeliveredEvent from(Order order) {
        return new OrderDeliveredEvent(UUID.randomUUID(), Instant.now(), order.getId(),
                order.getCourierId(), order.getPrice(), order.getDeliveredAt());
    }

    @Override
    public String routingKey() {
        return ROUTING_KEY;
    }
}
