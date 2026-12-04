package com.delivery.order.service;

import com.delivery.order.client.CourierClient;
import com.delivery.order.dto.CourierResponse;
import com.delivery.order.exception.CourierServiceUnavailableException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class CourierGateway {

    private static final Set<Integer> NO_COURIER_STATUSES = Set.of(404, 409, 422);

    private final CourierClient courierClient;

    public Optional<CourierResponse> findAvailable() {
        try {
            return Optional.ofNullable(courierClient.getAvailableCourier());
        } catch (FeignException ex) {
            if (NO_COURIER_STATUSES.contains(ex.status())) {
                return Optional.empty();
            }
            log.error("Courier service call failed, status={}", ex.status(), ex);
            throw new CourierServiceUnavailableException();
        }
    }
}
