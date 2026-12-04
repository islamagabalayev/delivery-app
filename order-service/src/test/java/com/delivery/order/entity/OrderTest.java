package com.delivery.order.entity;

import com.delivery.order.enums.OrderStatus;
import com.delivery.order.exception.InvalidOrderStateException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private Order newOrder() {
        return Order.create(1L, "A", "B", new BigDecimal("5.00"), new BigDecimal("6.00"));
    }

    @Test
    void followsFullLifecycle() {
        Order order = newOrder();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);

        order.assignTo(7L);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.ASSIGNED);
        assertThat(order.getCourierId()).isEqualTo(7L);

        order.pickUp();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PICKED_UP);
        assertThat(order.getPickedUpAt()).isNotNull();

        order.deliver();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
        assertThat(order.getDeliveredAt()).isNotNull();
    }

    @Test
    void cannotDeliverBeforePickup() {
        Order order = newOrder();
        order.assignTo(7L);

        assertThatThrownBy(order::deliver).isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void cannotUpdateAfterDelivered() {
        Order order = newOrder();
        order.assignTo(7L);
        order.pickUp();
        order.deliver();

        assertThatThrownBy(order::deliver).isInstanceOf(InvalidOrderStateException.class);
        assertThatThrownBy(order::pickUp).isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void cannotPickUpUnassignedOrder() {
        assertThatThrownBy(() -> newOrder().pickUp()).isInstanceOf(InvalidOrderStateException.class);
    }
}
