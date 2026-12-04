package com.delivery.order.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "delivery.messaging")
public record MessagingProperties(String exchange) {
}
