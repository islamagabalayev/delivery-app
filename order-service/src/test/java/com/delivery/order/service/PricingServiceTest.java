package com.delivery.order.service;

import com.delivery.order.config.PricingProperties;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PricingServiceTest {

    private final PricingService pricingService =
            new PricingService(new PricingProperties(new BigDecimal("2.00"), new BigDecimal("0.80")));

    @Test
    void calculatesBaseFeePlusDistanceFee() {
        assertThat(pricingService.calculate(new BigDecimal("5"))).isEqualByComparingTo("6.00");
    }

    @Test
    void roundsToTwoDecimals() {
        assertThat(pricingService.calculate(new BigDecimal("3.333"))).isEqualByComparingTo("4.67");
    }
}
