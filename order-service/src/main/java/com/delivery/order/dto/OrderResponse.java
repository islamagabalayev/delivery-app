package com.delivery.order.dto;

import com.delivery.order.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        Long customerId,
        Long courierId,
        String pickupAddress,
        String deliveryAddress,
        BigDecimal distanceKm,
        BigDecimal price,
        OrderStatus status,
        Instant createdAt,
        Instant updatedAt,
        Instant pickedUpAt,
        Instant deliveredAt
) {
}
