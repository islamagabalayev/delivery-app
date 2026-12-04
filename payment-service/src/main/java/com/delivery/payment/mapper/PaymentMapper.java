package com.delivery.payment.mapper;

import com.delivery.payment.dto.PaymentResponse;
import com.delivery.payment.entity.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getOrderId(), p.getCourierId(),
                p.getAmount(), p.getStatus(), p.getCreatedAt(), p.getPaidAt());
    }
}
