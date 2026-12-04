package com.delivery.order.mapper;

import com.delivery.order.dto.OrderResponse;
import com.delivery.order.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getCourierId(),
                order.getPickupAddress(),
                order.getDeliveryAddress(),
                order.getDistanceKm(),
                order.getPrice(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getPickedUpAt(),
                order.getDeliveredAt());
    }
}
