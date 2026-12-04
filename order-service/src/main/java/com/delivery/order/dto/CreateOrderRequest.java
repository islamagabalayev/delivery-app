package com.delivery.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateOrderRequest(
        @NotNull Long customerId,
        @NotBlank @Size(max = 500) String pickupAddress,
        @NotBlank @Size(max = 500) String deliveryAddress,
        @NotNull @Positive BigDecimal distanceKm
) {
}
