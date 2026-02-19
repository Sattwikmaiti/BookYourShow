# API – All HTTP endpoints (via Gateway base: `http://localhost:8080`)

Use these with Postman or curl. Replace `localhost:8080` with gateway; for direct service use ports below.

---

## 1. Search (no DB)

**GET** `/api/search?q=<prefix>`

- **Example:** `GET http://localhost:8080/api/search?q=av`
- **Body:** none
- **Response:** JSON list of movie titles matching prefix

---

## 2. Users (PostgreSQL – booking DB)

**POST** `/api/users` – create user

- **Body:**
```json
{
  "name": "Alice",
  "email": "alice@example.com"
}
```
- **Response:** `{ "id": "<uuid>", "name": "Alice", "email": "..." }`

**GET** `/api/users` – list all users

- **Body:** none

**GET** `/api/users/{id}` – get user by UUID

- **Body:** none

---

## 3. Shows (PostgreSQL – booking DB)

**POST** `/api/shows` – create show

- **Body:**
```json
{
  "movieName": "Avatar",
  "showTime": "2025-03-01T19:00:00Z"
}
```
- **Response:** `{ "id": "<uuid>", "movieName": "Avatar", "showTime": "..." }`

**GET** `/api/shows` – list all shows

**GET** `/api/shows/{id}` – get show by UUID

---

## 4. Show seats (PostgreSQL – booking DB)

**POST** `/api/shows/{showId}/seats` – add seats for a show

- **URL:** `POST http://localhost:8080/api/shows/<show-uuid>/seats`
- **Body:** `["A1", "A2", "A3", "B1", "B2"]`
- **Response:** list of show_seats

**GET** `/api/shows/{showId}/seats` – list seats for show

- **Body:** none

**GET** `/api/shows/{showId}/seats/availability` – seat availability (AVAILABLE, LOCKED, CONFIRMED)

- **Body:** none
- **Response:** `[{ "seatId": "A1", "status": "AVAILABLE" }, { "seatId": "A2", "status": "LOCKED" }, ...]`
- **Cache:** Redis, 3 sec TTL. Poll every 5s for concert-scale. Invalidated on lock/confirm/release.

---

## 5. Bookings (lock / confirm / release)

All use **UUIDs** for `showId` and `userId` (from users and shows you created). Lock validates user, show, and seats exist in DB.

**POST** `/api/bookings/lock` – lock seats

- **Body:**
```json
{
  "showId": "<show-uuid>",
  "seatIds": ["A1", "A2"],
  "userId": "<user-uuid>"
}
```
- **Response:** `{ "success": true, "lockId": "...", "message": "..." }` or `success: false` if seat already locked / validation failed

**POST** `/api/bookings/confirm` – pay and confirm (user notified via Kafka)

- **Body:**
```json
{
  "lockId": "<from lock response>",
  "showId": "<show-uuid>",
  "seatIds": ["A1", "A2"],
  "userId": "<user-uuid>",
  "amount": 500
}
```
- **Response:** 200 OK

**POST** `/api/bookings/release` – release lock

- **Body:**
```json
{
  "showId": "<show-uuid>",
  "seatIds": ["A1", "A2"],
  "userId": "<user-uuid>"
}
```

---

## 6. Payment (PostgreSQL – idempotent by lockId)

**POST** `/api/payments/pay`

- **Body:**
```json
{
  "lockId": "<lockId>",
  "amount": 500,
  "currency": "INR"
}
```
- **Response:** `{ "paymentId": "...", "lockId": "...", "status": "PAID", "idempotent": false }`  
  Same `lockId` again returns same payment, `idempotent: true`, no double charge.

---

## 7. Concurrency test (separate service, port 8090)

**POST** `http://localhost:8090/test/concurrent-lock` – two users lock same seat in parallel

- **Body:**
```json
{
  "showId": "<show-uuid>",
  "seatId": "A1",
  "user1": "<user1-uuid>",
  "user2": "<user2-uuid>"
}
```
- **Response:** `{ "request1": { "success": true, ... }, "request2": { "success": false, ... }, "concurrencyOk": true }`  
  One succeeds, one fails with “already locked”.

---

## Service ports (direct call, no gateway)

| Service   | Port |
|----------|------|
| API Gateway | 8080 |
| Search   | 8081 |
| Booking  | 8082 |
| Seat-Lock (HTTP) | 8083 |
| Notification | 8084 |
| Payment  | 8085 |
| Concurrency test | 8090 |

---

## Suggested test order (PostgreSQL)

1. **POST** `/api/users` → get `user-id`
2. **POST** `/api/shows` → get `show-id`
3. **POST** `/api/shows/{show-id}/seats` with `["A1","A2"]`
4. **POST** `/api/bookings/lock` with showId, userId, seatIds → get `lockId`
5. **POST** `/api/bookings/confirm` with lockId, showId, seatIds, userId, amount
6. **POST** `http://localhost:8090/test/concurrent-lock` with showId, seatId A1, user1, user2 → verify one success, one failure
