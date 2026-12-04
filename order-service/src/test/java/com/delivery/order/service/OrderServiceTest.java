package com.delivery.order.service;

import com.delivery.order.config.PricingProperties;
import com.delivery.order.dto.CourierResponse;
import com.delivery.order.dto.CreateOrderRequest;
import com.delivery.order.dto.OrderResponse;
import com.delivery.order.entity.Order;
import com.delivery.order.enums.OrderStatus;
import com.delivery.order.event.OrderAssignedEvent;
import com.delivery.order.event.OrderCreatedEvent;
import com.delivery.order.event.OrderDeliveredEvent;
import com.delivery.order.exception.InvalidOrderStateException;
import com.delivery.order.exception.NoCourierAvailableException;
import com.delivery.order.mapper.OrderMapper;
import com.delivery.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CourierGateway courierGateway;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private PlatformTransactionManager transactionManager;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        PricingService pricingService =
                new PricingService(new PricingProperties(new BigDecimal("2.00"), new BigDecimal("0.80")));
        orderService = new OrderService(orderRepository, courierGateway, pricingService,
                new OrderMapper(), eventPublisher, new TransactionTemplate(transactionManager));
    }

    @Test
    void createAssignsCourierAndPublishesCreatedThenAssigned() {
        when(courierGateway.findAvailable()).thenReturn(Optional.of(new CourierResponse(7L, "Ali", "FREE")));
        when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.create(
                new CreateOrderRequest(1L, "A", "B", new BigDecimal("5")));

        assertThat(response.status()).isEqualTo(OrderStatus.ASSIGNED);
        assertThat(response.courierId()).isEqualTo(7L);
        assertThat(response.price()).isEqualByComparingTo("6.00");

        InOrder order = inOrder(eventPublisher);
        order.verify(eventPublisher).publishEvent(any(OrderCreatedEvent.class));
        order.verify(eventPublisher).publishEvent(any(OrderAssignedEvent.class));
    }

    @Test
    void createRejectsOrderWhenNoCourierAndPublishesNothing() {
        when(courierGateway.findAvailable()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.create(new CreateOrderRequest(1L, "A", "B", new BigDecimal("5"))))
                .isInstanceOf(NoCourierAvailableException.class);

        verifyNoInteractions(orderRepository, eventPublisher);
    }

    @Test
    void deliverPublishesDeliveredEvent() {
        Order order = pickedUpOrder();
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        OrderResponse response = orderService.deliver(order.getId());

        assertThat(response.status()).isEqualTo(OrderStatus.DELIVERED);
        org.mockito.Mockito.verify(eventPublisher).publishEvent(any(OrderDeliveredEvent.class));
    }

    @Test
    void deliverBeforePickupFailsWithoutEvent() {
        Order order = Order.create(1L, "A", "B", new BigDecimal("5"), new BigDecimal("6"));
        order.setId(UUID.randomUUID());
        order.assignTo(7L);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.deliver(order.getId()))
                .isInstanceOf(InvalidOrderStateException.class);

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void deliverAfterDeliveredFailsWithoutEvent() {
        Order order = pickedUpOrder();
        order.deliver();
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.deliver(order.getId()))
                .isInstanceOf(InvalidOrderStateException.class);

        verifyNoInteractions(eventPublisher);
    }

    private Order pickedUpOrder() {
        Order order = Order.create(1L, "A", "B", new BigDecimal("5"), new BigDecimal("6"));
        order.setId(UUID.randomUUID());
        order.assignTo(7L);
        order.pickUp();
        return order;
    }
}
