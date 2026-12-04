CREATE TABLE orders (
    id               UUID           PRIMARY KEY,
    customer_id      BIGINT         NOT NULL,
    courier_id       BIGINT,
    pickup_address   VARCHAR(500)   NOT NULL,
    delivery_address VARCHAR(500)   NOT NULL,
    distance_km      NUMERIC(10, 2) NOT NULL,
    price            NUMERIC(12, 2) NOT NULL,
    status           VARCHAR(20)    NOT NULL,
    version          BIGINT         NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ    NOT NULL,
    updated_at       TIMESTAMPTZ    NOT NULL,
    picked_up_at     TIMESTAMPTZ,
    delivered_at     TIMESTAMPTZ
);

CREATE INDEX idx_orders_status ON orders (status);
CREATE INDEX idx_orders_courier_id ON orders (courier_id);
CREATE INDEX idx_orders_customer_id ON orders (customer_id);

CREATE UNIQUE INDEX uq_orders_active_courier
    ON orders (courier_id)
    WHERE status IN ('ASSIGNED', 'PICKED_UP');
