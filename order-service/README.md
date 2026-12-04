# Order Service

Çatdırılma sisteminin sifariş xidməti. Sifarişin həyat dövrünü idarə edir, kuryeri Courier Service-dən (Feign) alır, hadisələri RabbitMQ-ya yazır.

## İşə salmaq

```bash
docker compose up --build
```

Servis `http://localhost:8082`, RabbitMQ panel `http://localhost:15672` (guest/guest), Postgres `localhost:5433`.

Courier Service ayrıca işləməlidir (`COURIER_SERVICE_URL`, default `http://host.docker.internal:8081`).

Lokal (Docker-siz servis): `docker compose up order-db rabbitmq`, sonra `mvn spring-boot:run`.

## Endpointlər

| Metod | Yol | Təsvir |
|-------|-----|--------|
| POST | `/api/orders` | Sifariş yarat (kuryer təyin olunur) |
| GET | `/api/orders/{id}` | Sifarişi gətir |
| GET | `/api/orders?status=&courierId=&customerId=&page=&size=` | Siyahı |
| POST | `/api/orders/{id}/pickup` | ASSIGNED → PICKED_UP |
| POST | `/api/orders/{id}/deliver` | PICKED_UP → DELIVERED |

Nümunə:

```json
POST /api/orders
{
  "customerId": 1,
  "pickupAddress": "Nizami küç. 10",
  "deliveryAddress": "Xətai pr. 25",
  "distanceKm": 5.5
}
```

Qiymət: `baseFee + perKm * distanceKm` (`PRICING_BASE_FEE`, `PRICING_PER_KM`).

## Hadisələr

Exchange: `delivery.exchange` (topic, durable, `DELIVERY_EXCHANGE`). Mesajlar JSON-dur, commit-dən sonra göndərilir.

| Routing key | Sahələr |
|-------------|---------|
| `order.created` | eventId, occurredAt, orderId, customerId, courierId, price |
| `order.assigned` | eventId, occurredAt, orderId, courierId |
| `order.delivered` | eventId, occurredAt, orderId, courierId, price, deliveredAt |

Kuryer tapılmasa sifariş rədd olunur (HTTP 409), heç bir hadisə göndərilmir.

## Courier Service kontraktı

`GET {COURIER_SERVICE_URL}{COURIER_AVAILABLE_PATH}` → `{ "id": 1, "name": "...", "status": "FREE" }`.
404 / 409 / 422 cavabı "kuryer yoxdur" sayılır. Default path: `/api/couriers/available`.

## Mühit dəyişənləri

`SERVER_PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD`, `COURIER_SERVICE_URL`, `COURIER_AVAILABLE_PATH`, `DELIVERY_EXCHANGE`, `PRICING_BASE_FEE`, `PRICING_PER_KM`.
