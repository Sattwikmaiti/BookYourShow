# API Gateway

Single entry point for the Movie Booking Backend. Routes client requests to the appropriate microservices (no auth).

## Responsibility

- Route `/api/search/**` → **Search Service** (port 8081)
- Route `/api/bookings/**` → **Booking Service** (port 8082)

## Tech Stack

- Spring Cloud Gateway (reactive)
- Java 21

## Configuration

- **Port:** 8080
- Routes defined in `application.yml`

## Run

```bash
mvn spring-boot:run
```

Requires Search Service and Booking Service to be running for full flow.
