package com.delivery.order.service;

import com.delivery.order.config.PricingProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class PricingService {

    private final PricingProperties properties;

    public BigDecimal calculate(BigDecimal distanceKm) {
        return properties.baseFee()
                .add(properties.perKm().multiply(distanceKm))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
