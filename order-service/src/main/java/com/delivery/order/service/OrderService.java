package com.delivery.order.service;

import com.delivery.order.dto.CourierResponse;
import com.delivery.order.dto.CreateOrderRequest;
import com.delivery.order.dto.OrderResponse;
import com.delivery.order.entity.Order;
import com.delivery.order.enums.OrderStatus;
import com.delivery.order.event.OrderAssignedEvent;
import com.delivery.order.event.OrderCreatedEvent;
import com.delivery.order.event.OrderDeliveredEvent;
import com.delivery.order.exception.NoCourierAvailableException;
import com.delivery.order.exception.OrderNotFoundException;
import com.delivery.order.mapper.OrderMapper;
import com.delivery.order.repository.OrderRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CourierGateway courierGateway;
    private final PricingService pricingService;
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final TransactionTemplate transactionTemplate;

    public OrderResponse create(CreateOrderRequest request) {
        BigDecimal price = pricingService.calculate(request.distanceKm());
        CourierResponse courier = courierGateway.findAvailable()
                .orElseThrow(NoCourierAvailableException::new);

        Order saved = transactionTemplate.execute(status -> {
            Order order = Order.create(request.customerId(), request.pickupAddress(),
                    request.deliveryAddress(), request.distanceKm(), price);
            order.assignTo(courier.id());
            Order persisted = orderRepository.saveAndFlush(order);
            eventPublisher.publishEvent(OrderCreatedEvent.from(persisted));
            eventPublisher.publishEvent(OrderAssignedEvent.from(persisted));
            return persisted;
        });

        return orderMapper.toResponse(saved);
    }

    @Transactional
    public OrderResponse pickUp(UUID id) {
        Order order = getOrder(id);
        order.pickUp();
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse deliver(UUID id) {
        Order order = getOrder(id);
        order.deliver();
        eventPublisher.publishEvent(OrderDeliveredEvent.from(order));
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(UUID id) {
        return orderMapper.toResponse(getOrder(id));
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> findAll(OrderStatus status, Long courierId, Long customerId, Pageable pageable) {
        Specification<Order> specification = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(builder.equal(root.get("status"), status));
            }
            if (courierId != null) {
                predicates.add(builder.equal(root.get("courierId"), courierId));
            }
            if (customerId != null) {
                predicates.add(builder.equal(root.get("customerId"), customerId));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        return orderRepository.findAll(specification, pageable).map(orderMapper::toResponse);
    }

    private Order getOrder(UUID id) {
        return orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}
