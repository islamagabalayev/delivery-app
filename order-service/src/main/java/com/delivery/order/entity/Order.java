package com.delivery.order.entity;

import com.delivery.order.enums.OrderStatus;
import com.delivery.order.exception.InvalidOrderStateException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter
    private UUID id;

    @Column(nullable = false)
    private Long customerId;

    private Long courierId;

    @Column(nullable = false, length = 500)
    private String pickupAddress;

    @Column(nullable = false, length = 500)
    private String deliveryAddress;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal distanceKm;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Version
    private Long version;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    private Instant pickedUpAt;

    private Instant deliveredAt;

    public static Order create(Long customerId, String pickupAddress, String deliveryAddress,
                               BigDecimal distanceKm, BigDecimal price) {
        Order order = new Order();
        order.customerId = customerId;
        order.pickupAddress = pickupAddress;
        order.deliveryAddress = deliveryAddress;
        order.distanceKm = distanceKm;
        order.price = price;
        order.status = OrderStatus.CREATED;
        return order;
    }

    public void assignTo(Long courierId) {
        if (status != OrderStatus.CREATED) {
            throw new InvalidOrderStateException("Only a CREATED order can be assigned, current status: " + status);
        }
        this.courierId = courierId;
        this.status = OrderStatus.ASSIGNED;
    }

    public void pickUp() {
        if (status == OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException("Order is already DELIVERED and cannot be updated");
        }
        if (status != OrderStatus.ASSIGNED) {
            throw new InvalidOrderStateException("Only an ASSIGNED order can be picked up, current status: " + status);
        }
        this.status = OrderStatus.PICKED_UP;
        this.pickedUpAt = Instant.now();
    }

    public void deliver() {
        if (status == OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException("Order is already DELIVERED and cannot be updated");
        }
        if (status != OrderStatus.PICKED_UP) {
            throw new InvalidOrderStateException("Order must be PICKED_UP before delivery, current status: " + status);
        }
        this.status = OrderStatus.DELIVERED;
        this.deliveredAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
