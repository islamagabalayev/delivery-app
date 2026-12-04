package com.delivery.order.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "delivery.pricing")
public record PricingProperties(BigDecimal baseFee, BigDecimal perKm) {
}
