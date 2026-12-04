package com.delivery.payment.listener;

import com.delivery.payment.config.RabbitMQConfig;
import com.delivery.payment.event.OrderCreatedEvent;
import com.delivery.payment.event.OrderDeliveredEvent;
import com.delivery.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final PaymentService paymentService;

    @RabbitListener(queues = RabbitMQConfig.ORDER_CREATED_QUEUE)
    public void onOrderCreated(OrderCreatedEvent event) {
        paymentService.createPending(event);
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_DELIVERED_QUEUE)
    public void onOrderDelivered(OrderDeliveredEvent event) {
        paymentService.markPaid(event);
    }
}
