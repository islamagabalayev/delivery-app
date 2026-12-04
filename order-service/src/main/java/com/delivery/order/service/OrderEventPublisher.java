package com.delivery.order.service;

import com.delivery.order.config.MessagingProperties;
import com.delivery.order.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final MessagingProperties properties;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(OrderEvent event) {
        try {
            rabbitTemplate.convertAndSend(properties.exchange(), event.routingKey(), event);
            log.info("Published {} eventId={}", event.routingKey(), event.eventId());
        } catch (Exception ex) {
            log.error("Failed to publish {} eventId={}", event.routingKey(), event.eventId(), ex);
        }
    }
}
