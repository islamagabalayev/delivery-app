package com.delivery.payment.service;

import com.delivery.payment.config.RabbitMQConfig;
import com.delivery.payment.dto.PaymentResponse;
import com.delivery.payment.entity.Payment;
import com.delivery.payment.enums.PaymentStatus;
import com.delivery.payment.event.OrderCreatedEvent;
import com.delivery.payment.event.OrderDeliveredEvent;
import com.delivery.payment.event.PaymentCompletedEvent;
import com.delivery.payment.exception.PaymentNotFoundException;
import com.delivery.payment.mapper.PaymentMapper;
import com.delivery.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final RabbitTemplate rabbitTemplate;

    /** ORDER_CREATED -> PENDING ödəniş yaradılır (eyni sifariş təkrar gəlsə, ikinci dəfə yaradılmır). */
    @Transactional
    public void createPending(OrderCreatedEvent event) {
        if (paymentRepository.existsByOrderId(event.getOrderId())) {
            log.info("Payment for order {} already exists, skipping", event.getOrderId());
            return;
        }
        Payment payment = Payment.builder()
                .orderId(event.getOrderId())
                .courierId(event.getCourierId())
                .amount(event.getPrice())
                .status(PaymentStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
        paymentRepository.save(payment);
    }

    /** ORDER_DELIVERED -> ödəniş PAID olur və PaymentCompleted faktı yayımlanır. */
    @Transactional
    public void markPaid(OrderDeliveredEvent event) {
        Payment payment = paymentRepository.findByOrderId(event.getOrderId()).orElse(null);
        if (payment == null) {
            log.warn("No payment found for delivered order {}", event.getOrderId());
            return;
        }
        if (payment.getStatus() == PaymentStatus.PAID) {
            return;
        }
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        rabbitTemplate.convertAndSend(RabbitMQConfig.PAYMENT_EXCHANGE,
                RabbitMQConfig.PAYMENT_COMPLETED_KEY,
                new PaymentCompletedEvent(payment.getOrderId(), payment.getId(), payment.getAmount()));
    }

    public List<PaymentResponse> getAll() {
        return paymentRepository.findAll().stream().map(paymentMapper::toResponse).toList();
    }

    public PaymentResponse getById(Long id) {
        return paymentRepository.findById(id)
                .map(paymentMapper::toResponse)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + id));
    }

    public PaymentResponse getByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .map(paymentMapper::toResponse)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found for order: " + orderId));
    }
}
