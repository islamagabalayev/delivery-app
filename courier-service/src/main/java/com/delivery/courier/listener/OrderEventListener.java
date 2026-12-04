package com.delivery.courier.listener;

import com.delivery.courier.config.RabbitMQConfig;
import com.delivery.courier.enums.CourierStatus;
import com.delivery.courier.event.OrderAssignedEvent;
import com.delivery.courier.event.OrderDeliveredEvent;
import com.delivery.courier.service.CourierService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final CourierService courierService;

    @RabbitListener(queues = RabbitMQConfig.ASSIGNED_QUEUE)
    public void handleOrderAssigned(OrderAssignedEvent event) {
        courierService.updateStatus(event.getCourierId(), CourierStatus.BUSY);
    }

    @RabbitListener(queues = RabbitMQConfig.DELIVERED_QUEUE)
    public void handleOrderDelivered(OrderDeliveredEvent event) {
        courierService.updateStatus(event.getCourierId(), CourierStatus.FREE);
    }
}