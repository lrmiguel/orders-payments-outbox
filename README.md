# Event-Driven Microservices with Transactional Outbox, Debezium, and Kafka

This project demonstrates a **production-style event-driven microservice
architecture** solving the **dual-write problem** using the
**Transactional Outbox Pattern with Debezium CDC and Kafka**.

The system models a simple e-commerce workflow:

1.  A client creates an order
2.  The order service emits an `OrderCreated` event via the outbox
    pattern
3.  Debezium captures the outbox event and publishes it to Kafka
4.  The payment service consumes the event and processes the payment
5.  The payment service emits either `PaymentApproved` or
    `PaymentRejected`
6.  The order service consumes the payment event and updates the order
    status

The project demonstrates how to build **reliable distributed systems
using eventual consistency**.

------------------------------------------------------------------------

# Architecture Overview

``` mermaid
flowchart LR
    Client --> OrdersService

    OrdersService --> OrdersDB
    OrdersDB --> DebeziumOrders
    DebeziumOrders --> Kafka

    Kafka --> PaymentService

    PaymentService --> PaymentsDB
    PaymentsDB --> DebeziumPayments
    DebeziumPayments --> Kafka

    Kafka --> OrdersService
```

------------------------------------------------------------------------

# Key Architectural Patterns

## Transactional Outbox Pattern

Each service writes domain changes **and the outgoing event** in the
same database transaction.

Example:

``` sql
BEGIN TRANSACTION
INSERT INTO orders (...)
INSERT INTO outbox_event (...)
COMMIT
```

Debezium then reads the outbox table through CDC and publishes the event
to Kafka.

This eliminates the **dual-write problem**.

------------------------------------------------------------------------

## Change Data Capture (CDC)

Debezium monitors the database WAL (Write-Ahead Log) and converts table
changes into Kafka events.

Benefits:

-   no polling
-   no message loss
-   no distributed transactions

------------------------------------------------------------------------

## Idempotent Consumers

Kafka guarantees **at-least-once delivery**, so consumers must be
idempotent.

The payment service stores processed message IDs:

    processed_message

This ensures duplicate messages are safely ignored.

------------------------------------------------------------------------

## Database per Service

Each microservice owns its database.

  Service           Database
  ----------------- -------------
  orders_service    orders_db
  payment_service   payments_db

This prevents cross-service coupling and allows independent schema
evolution.

------------------------------------------------------------------------

# Project Structure

    orders-payments-outbox
    │
    ├── contracts
    │   └── shared event DTOs
    │
    ├── orders_service
    │   ├── domain
    │   ├── application
    │   ├── adapters
    │   ├── infrastructure
    │   └── db/migration (Flyway)
    │
    ├── payment_service
    │   ├── domain
    │   ├── application
    │   ├── adapters
    │   ├── infrastructure
    │   └── db/migration (Flyway)
    │
    ├── docker-compose.yml
    ├── kafka_connect
    │   ├── register-connector.sh
    │   ├── orders-outbox-connector.json
    │   └── payments-outbox-connector.json
    │
    └── README.md

------------------------------------------------------------------------

# Technologies Used

  Technology       Purpose
  ---------------- ------------------------
  Kotlin           Application language
  Spring Boot      Microservice framework
  Kafka            Event streaming
  Debezium         CDC from PostgreSQL
  PostgreSQL       Databases
  Flyway           Database migrations
  Docker Compose   Local infrastructure
  Gradle           Build system

------------------------------------------------------------------------

# Event Flow

## 1. Client creates an order

    POST /orders

Order service writes:

    orders
    outbox_event

in the **same transaction**.

------------------------------------------------------------------------

## 2. Debezium publishes event

Debezium reads the outbox change and publishes:

    OrderCreated

to Kafka.

Topic example:

    orders.events

------------------------------------------------------------------------

## 3. Payment service processes event

Payment service consumes:

    OrderCreated

and creates a payment.

------------------------------------------------------------------------

## 4. Payment service emits event

Payment service writes to its own outbox table:

    PaymentApproved
    or
    PaymentRejected

------------------------------------------------------------------------

## 5. Orders service updates order

Orders service consumes the payment event and updates order state.

Example transitions:

    CREATED -> CONFIRMED
    CREATED -> REJECTED

------------------------------------------------------------------------

# Example Database Tables

## orders_service

    orders
    order_items
    outbox_event

## payment_service

    payments
    processed_message
    outbox_event

------------------------------------------------------------------------

# Running the Project

## 1. Start infrastructure

    docker compose up -d

This starts:

-   Kafka
-   Zookeeper
-   PostgreSQL
-   Kafka Connect
-   Debezium connectors

------------------------------------------------------------------------

## 2. Start services

    ./gradlew :orders_service:bootRun
    ./gradlew :payment_service:bootRun

------------------------------------------------------------------------

## 3. Create an order

Example request:

    POST http://localhost:8081/orders

Body:

``` json
{
  "customerId": "customer-1",
  "items": [
    {
      "productId": "product-1",
      "quantity": 2,
      "unitPrice": 10.00
    }
  ]
}
```

------------------------------------------------------------------------

## 4. Observe event flow

You should see:

1.  Order inserted in `orders_db`
2.  `OrderCreated` row in `orders_db.outbox_event`
3.  Debezium publishes event to Kafka
4.  Payment service creates payment
5.  Payment outbox event emitted
6.  Order updated to `CONFIRMED`

------------------------------------------------------------------------

# Verify Connectors

Check connectors:

    curl http://localhost:8083/connectors

Expected output:

    [
     "orders-outbox-connector",
     "payments-outbox-connector"
    ]

Check status:

    curl http://localhost:8083/connectors/orders-outbox-connector/status
    curl http://localhost:8083/connectors/payments-outbox-connector/status

------------------------------------------------------------------------

# Example Topics

    orders.events
    payments.events

------------------------------------------------------------------------

# Testing

Run tests:

    ./gradlew test

Integration tests cover:

-   Transactional outbox persistence
-   Idempotent consumer logic
-   Duplicate event handling
-   Order confirmation after payment

------------------------------------------------------------------------

# Known Trade-offs

This project intentionally focuses on the **core transactional outbox +
CDC architecture**.

Several production concerns are simplified.

### 1. At-least-once delivery

Kafka provides at-least-once guarantees.

Consumers must be idempotent.

Handled using:

    processed_message table

------------------------------------------------------------------------

### 2. JSON payloads instead of schema registry

Events use JSON serialization.

Production systems often use:

-   Avro
-   Protobuf
-   Schema Registry

This project avoids them to keep the core architecture simpler.

------------------------------------------------------------------------

### 3. No distributed transactions

The system uses **eventual consistency**.

Temporary inconsistencies may occur between services.

------------------------------------------------------------------------

### 4. CDC infrastructure complexity

Debezium and Kafka Connect introduce operational overhead.

------------------------------------------------------------------------

### 5. Simplified payment logic

Payment approval is intentionally simple.

The goal is demonstrating architecture rather than payment processing.

------------------------------------------------------------------------

### 6. No Saga orchestrator

This project uses **event choreography**, not orchestration.

A full Saga orchestration engine is intentionally out of scope.

------------------------------------------------------------------------

# Possible Extensions

Future improvements could include:

-   Kafka Schema Registry
-   Dead-letter queue handling
-   Saga orchestration
-   OpenTelemetry observability
-   Kubernetes deployment
-   Contract testing

------------------------------------------------------------------------

# Why This Project Exists

Many microservice examples ignore the **dual-write problem**.

This project demonstrates how to build reliable distributed systems
using:

-   Transactional Outbox
-   Change Data Capture
-   Event-driven communication
-   Idempotent consumers
-   Database per service

These patterns are widely used in production systems at companies such
as Netflix, Uber, and Shopify.

------------------------------------------------------------------------

# Author

Leonardo R. Miguel

Senior Software Engineer focused on distributed systems, backend
architecture, and event-driven design.

## License

MIT