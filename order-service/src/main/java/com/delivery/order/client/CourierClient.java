package com.delivery.order.client;

import com.delivery.order.dto.CourierResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "courier-service", url = "${courier-service.url}")
public interface CourierClient {

    @GetMapping("${courier-service.available-path}")
    CourierResponse getAvailableCourier();
}