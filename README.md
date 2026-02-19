# Movie Booking Backend

Microservices-based movie booking backend (SDE-2 level): **API Gateway**, **Search Service** (Trie + Redis), **Seat-Lock Service** (gRPC + Redisson), with optional Booking and Notification services.

## Build

```bash
mvn clean install -DskipTests
```

## Prerequisites

- **Java 21**, **Maven 3.8+**
- **PostgreSQL** – Database name and user: **postgres** (password: set `POSTGRES_PASSWORD` env or default `postgres`). Used by: **payment-service**, **notification-service**, **booking-service** (users, shows, show_seats, bookings), **search-service** (cache-aside: reads `shows` when Redis empty). View in **pgAdmin**.
- **Redis** – Search uses one instance (6379). Seat-Lock uses **Redlock** with **3 instances** (6379, 6380, 6381).
- **Kafka** (port 9092) – Booking Service (producer), Notification Service (consumer)

### Start infrastructure (Docker)

```bash
docker compose up -d
```

This starts **PostgreSQL** (5432), **3 Redis** (ports 6379, 6380, 6381), Zookeeper, and Kafka. Search Service uses only the first Redis (6379); Seat-Lock Service uses all three for Redlock.

## Run Services

Start in this order (each in a separate terminal):

1. **Seat-Lock Service** (HTTP 8083, gRPC 9090) – needs Redis  
   `cd seat-lock-service && mvn spring-boot:run`

2. **Search Service** (8081) – needs Redis + PostgreSQL (cache-aside from `shows` table)  
   `cd search-service && mvn spring-boot:run`

3. **Payment Service** (8085) – mock payment, idempotent by lockId  
   `cd payment-service && mvn spring-boot:run`

4. **Booking Service** (8082) – needs Seat-Lock gRPC (9090), Payment (8085), Kafka, Redis (availability cache)  
   `cd booking-service && mvn spring-boot:run`

5. **Notification Service** (8084) – needs Kafka (user notified after confirm)  
   `cd notification-service && mvn spring-boot:run`

6. **API Gateway** (8080)  
   `cd api-gateway && mvn spring-boot:run`

Or use **`run-all.ps1`** (PowerShell) to start infrastructure and get the same commands.

## Test

- **Search (via Gateway):** `GET http://localhost:8080/api/search?q=av`  
  Returns movie titles matching prefix (e.g. "Avatar", "Avengers Endgame") from Trie + Redis cache.
- **Search (direct):** `GET http://localhost:8081/api/search?q=av`
- **Users, shows, seats (PostgreSQL):** Create user → create show → add seats for show. Use returned UUIDs in lock/confirm. See **API.md**.
- **Bookings (via Gateway):** Lock/confirm/release use **UUID** `showId` and `userId` (from DB). Payment is idempotent by lockId. User notified via Kafka after confirm.
- **Concurrency test:** `POST http://localhost:8090/test/concurrent-lock` with showId, seatId, user1, user2 (UUIDs) – one lock wins, one fails.

## Modules

| Module                 | Port(s)    | Description                              |
|------------------------|------------|------------------------------------------|
| api-gateway            | 8080       | Routes /api/search, /api/bookings, /api/payments |
| search-service         | 8081       | Trie + Redis (cache-aside from PostgreSQL `shows`) |
| seat-lock-service      | 8083, 9090 | gRPC seat lock with Redisson Redlock     |
| payment-service        | 8085       | Mock payment; idempotent by lockId, no double charge |
| booking-service        | 8082       | Lock → Pay → Confirm; gRPC + Kafka       |
| notification-service   | 8084       | Kafka consumer; user notified after confirm |
| grpc-contract             | —          | Proto + stubs for seat lock              |
| concurrency-test-service  | 8090       | POST /test/concurrent-lock – test seat concurrency |

**Full API list (method, path, body):** see **API.md**. Each service has its own **README.md** in its folder.

## Troubleshooting

- **`java.lang.ExceptionInInitializerError`** – Often from Lombok + Java 24. Use **JDK 21** in the IDE (File → Project Structure → Project SDK). If it happens in **seat-lock-service**, try: `-Dio.netty.transport.noNative=true`.
- **Connection to localhost:5432 refused** – Start **PostgreSQL** (e.g. `docker compose up -d`). Booking, payment, notification, and search services need it.
- **Search returns []** – Cache-aside: Redis and DB are empty. Create shows (via booking-service `/api/shows`) first; they populate the catalog on next Trie refresh (every 5 min or restart).
- **Payment 500** – Check payment-service logs or response body (now includes error message). Ensure PostgreSQL is running and `payments` table exists (Hibernate creates it on first run).

## Tech Stack

- Java 21, Spring Boot 3.4.1
- Spring Cloud Gateway, Spring Data Redis
- gRPC, Protocol Buffers, Redisson
- Maven
