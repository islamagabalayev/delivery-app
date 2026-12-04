package com.delivery.order.event;

import com.delivery.order.entity.Order;

import java.time.Instant;
import java.util.UUID;

public record OrderAssignedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID orderId,
        Long courierId
) implements OrderEvent {

    public static final String ROUTING_KEY = "order.assigned";

    public static OrderAssignedEvent from(Order order) {
        return new OrderAssignedEvent(UUID.randomUUID(), Instant.now(), order.getId(), order.getCourierId());
    }

    @Override
    public String routingKey() {
        return ROUTING_KEY;
    }
}
