package com.delivery.order.event;

import java.time.Instant;
import java.util.UUID;

public interface OrderEvent {

    UUID eventId();

    Instant occurredAt();

    String routingKey();
}
