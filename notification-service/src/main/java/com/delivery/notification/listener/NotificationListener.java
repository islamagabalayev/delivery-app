package com.delivery.notification.listener;

import com.delivery.notification.config.RabbitMQConfig;
import com.delivery.notification.event.OrderAssignedEvent;
import com.delivery.notification.event.OrderCreatedEvent;
import com.delivery.notification.event.OrderDeliveredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    @RabbitListener(queues = RabbitMQConfig.CREATED_QUEUE)
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("Order created: orderId={}, customerId={}, price={}",
                event.orderId(), event.customerId(), event.price());
    }

    @RabbitListener(queues = RabbitMQConfig.ASSIGNED_QUEUE)
    public void onOrderAssigned(OrderAssignedEvent event) {
        log.info("Courier assigned: orderId={}, courierId={}",
                event.orderId(), event.courierId());
    }

    @RabbitListener(queues = RabbitMQConfig.DELIVERED_QUEUE)
    public void onOrderDelivered(OrderDeliveredEvent event) {
        log.info("Order delivered: orderId={}, courierId={}, deliveredAt={}",
                event.orderId(), event.courierId(), event.deliveredAt());
    }
}
