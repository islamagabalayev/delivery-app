package com.delivery.order.event;

import com.delivery.order.entity.Order;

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
) implements OrderEvent {

    public static final String ROUTING_KEY = "order.created";

    public static OrderCreatedEvent from(Order order) {
        return new OrderCreatedEvent(UUID.randomUUID(), Instant.now(), order.getId(),
                order.getCustomerId(), order.getCourierId(), order.getPrice());
    }

    @Override
    public String routingKey() {
        return ROUTING_KEY;
    }
}
