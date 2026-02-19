# Search Service

Trie-based movie search with Redis-cached catalog. Powers the search bar with O(prefix length) autocomplete.

## Responsibility

- **GET /api/search?q=av** → Returns movie titles matching prefix (e.g. "Avatar", "Avengers Endgame").
- Trie built via **cache-aside**: Redis first → if empty, fetch from PostgreSQL (`shows` table) → write to Redis → build Trie. If both empty, returns [].
- Scheduled refresh of Trie every 5 minutes (re-runs cache-aside).

## Tech Stack

- Spring Boot, Spring Data Redis
- In-memory Trie for prefix search
- Java 21

## Configuration

- **Port:** 8081
- **Redis:** `spring.data.redis.host/port` (default localhost:6379)
- **Cache TTL:** `movie.search.cache-ttl-seconds` (default 300)

## Run

```bash
mvn spring-boot:run
```

Requires **Redis** (6379) and **PostgreSQL** (5432). Reads movie names from the shared `shows` table (same DB as booking-service). If both cache and DB are empty, search returns [].
