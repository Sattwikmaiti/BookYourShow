# Booking Service

REST API for seat lock, confirm, and release. Calls Seat-Lock service via gRPC and publishes `booking.confirmed` to Kafka on confirm.

## Port

8082

## Endpoints

- `GET /api/shows/{showId}/seats/availability` – Seat status (AVAILABLE, LOCKED, CONFIRMED), Redis-cached (3s TTL)
- `POST /api/bookings/lock` – Lock seats (body: showId, seatIds, userId)
- `POST /api/bookings/confirm` – Confirm and publish event (body: showId, seatIds, userId)
- `POST /api/bookings/release` – Release lock (body: showId, seatIds, userId)

## Depends on

Seat-Lock (gRPC localhost:9090), Kafka (localhost:9092), Redis (localhost:6379 for availability cache).
