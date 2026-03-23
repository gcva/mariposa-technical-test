# Mariposa — Order Processing System

A microservices system that consumes orders from Kafka, enriches them with customer and product data from Go REST APIs, and persists the results to MongoDB.

---

## Architecture

```
Kafka (orders topic)
       │
       ▼
mariposa-java-worker        ──► mariposa-go-customer  (port 8082)
  Spring Boot / WebFlux     ──► mariposa-go-product   (port 8081)
       │
       ▼
   MongoDB (orders)
   Redis   (locks + DLQ)
```

### Services

| Service | Language | Port | Role |
|---|---|---|---|
| `mariposa-java-worker` | Java 21 / Spring Boot | — | Kafka consumer, order enrichment, persistence |
| `mariposa-go-customer` | Go / Gin | 8082 | Customer lookup REST API |
| `mariposa-go-product` | Go / Gin | 8081 | Product catalog REST API |

---

## Processing Pipeline

1. Worker consumes an order message from Kafka: `{orderId, customerId, productIds[]}`
2. Checks Redis — skip permanently if the order has exceeded max DLQ attempts
3. Acquires a distributed Redis lock — skip if another instance is already processing it
4. Fetches customer and product details **in parallel** from the Go APIs
5. Validates: customer must exist and be active; all products must exist
6. Persists the enriched order to MongoDB
7. On success: clears the DLQ failure counter
8. On failure: increments the DLQ counter and re-throws
9. Always: releases the Redis lock

---

## Prerequisites

- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- [Go 1.26+](https://go.dev/dl/)
- [Java 21](https://adoptium.net/)
- [Maven 3.9+](https://maven.apache.org/download.cgi)

---

## Running Locally

### 1. Start Infrastructure

From the repository root:

```bash
docker compose up -d
```

Starts Kafka, Zookeeper, MongoDB, and Redis. Wait ~10 seconds for Kafka to fully initialize.

### 2. Start Go Services

**Product API** (port 8081):
```bash
cd mariposa-go-product
go run ./cmd/main.go
```

**Customer API** (port 8082):
```bash
cd mariposa-go-customer
go run ./cmd/main.go
```

### 3. Start the Java Worker

```bash
cd mariposa-java-worker
mvn spring-boot:run
```

Wait for:
```
Started WorkerApplication
```

### 4. Send a Test Order

Open the Kafka producer:
```bash
docker exec -it mariposa-kafka-1 kafka-console-producer --broker-list localhost:9092 --topic orders
```

When the `>` prompt appears, paste and press Enter:
```json
{"orderId":"order-001","customerId":"customer-1","productIds":["product-1","product-2"]}
```

Press `Ctrl+C` to exit the producer.

### 5. Verify the Result

```bash
docker exec -it mariposa-mongodb-1 mongosh mariposa --eval "db.orders.find().pretty()"
```

Expected output:
```json
{
  "_id": ObjectId("..."),
  "orderId": "order-001",
  "customerId": "customer-1",
  "products": [
    { "productId": "product-1", "name": "Laptop Pro", "description": "High-performance laptop", "price": "1299.99" },
    { "productId": "product-2", "name": "Wireless Mouse", "description": "Ergonomic wireless mouse", "price": "29.99" }
  ]
}
```

---

## Test Scenarios

| Scenario | Message | Expected result |
|---|---|---|
| Happy path | `customer-1` (active) + valid product IDs | Order saved to MongoDB |
| Inactive customer | `customer-2` (Bob, inactive) | `InactiveCustomerException`, DLQ counter incremented |
| Unknown product | any unknown product ID | `ProductNotFoundException`, DLQ counter incremented |
| Order retried 5 times | same `orderId` repeated | Permanently skipped after 5 DLQ attempts |
| Concurrent duplicates | same `orderId` sent simultaneously | Redis lock prevents double processing |

---

## Running Tests

**Go services:**
```bash
cd mariposa-go-customer && go test ./...
cd mariposa-go-product && go test ./...
```

**Java worker:**
```bash
cd mariposa-java-worker && mvn test
```

---

## Environment Variables

All services use sensible defaults that work out of the box with the provided `docker-compose.yml`.

### Go Services

| Variable | Default | Description |
|---|---|---|
| `SERVER_PORT` | `8081` / `8082` | Listening port |
| `SERVER_MODE` | `release` | Gin mode (`debug` or `release`) |

### Java Worker

| Variable | Default | Description |
|---|---|---|
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka broker |
| `KAFKA_TOPIC` | `orders` | Topic to consume |
| `KAFKA_GROUP_ID` | `mariposa-worker-group` | Consumer group |
| `MONGODB_URI` | `mongodb://localhost:27017/mariposa` | MongoDB connection |
| `REDIS_HOST` | `localhost` | Redis host |
| `REDIS_PORT` | `6379` | Redis port |
| `GO_PRODUCT_API_URL` | `http://localhost:8081` | Product API base URL |
| `GO_CUSTOMER_API_URL` | `http://localhost:8082` | Customer API base URL |
| `DLQ_MAX_ATTEMPTS` | `5` | Max failures before an order is permanently skipped |

---

## Resilience

The Java worker wraps all outbound API calls with three Resilience4j layers:

| Pattern | Config |
|---|---|
| **Retry** | 3 attempts, 500ms base, 2× exponential backoff |
| **Circuit Breaker** | Opens at 50% failure rate over a 10-call window |
| **Rate Limiter** | 50 requests/second per API |
