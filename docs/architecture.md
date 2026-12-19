# AgriSync Architecture

AgriSync separates operational coordination, optimization algorithms, and geospatial routing into a layered Java 21 / Spring Boot 3.3.5 REST API backed by MySQL 8 and Flyway, paired with a React + Vite + Tailwind CSS client.

## Core Modules

- **Security (`com.agrisync.security`)**: Stateless JWT authentication (HMAC-SHA256 via `jjwt`), BCrypt password hashing, per-user `token_version` revocation for instant logout and password-change invalidation, and strict RBAC (`FARMER`, `MACHINERY_OWNER`, `VEHICLE_OWNER`, `ADMIN`).
- **Locations & Road Connectivity**: Hierarchical `State -> District -> Mandal -> Village` model with explicit directed `village_road_connectivity` edges. Nearby farmer discovery enforces a 30 km cap and never assumes disconnected villages are reachable.
- **OpenRouteService Client (`optimization.routing`)**: Server-side only REST client fetching road distance and duration. All results are cached in `routing_cache`. Straight-line Haversine distance is never substituted as road distance.
- **Cooperative Machinery Optimization (`optimization.machinery`, `optimization.scheduling`)**: Matches verified and available machinery by type, crop compatibility, acreage capacity, date overlap, road connectivity, and sharing permissions. Orders tasks with Earliest Deadline First (EDF), preventing overlapping time slots and computing rental, mobilization, and cooperative savings using `BigDecimal` (`RoundingMode.HALF_UP`).
- **Transport Optimization (`optimization.transportation`)**: Groups open transportation requests bound for the same agricultural market and compatible pickup window. Runs First Fit Decreasing (FFD) bin packing sorted by cargo weight descending, verifying vehicle payload limits and road connectivity, and splits vehicle cost proportionally: `(vehicleCost * farmerWeight) / totalGroupWeight`.
- **Bookings & Concurrency Control**: Enforces state transitions `PROPOSED -> CONFIRMED -> IN_PROGRESS -> COMPLETED` (plus `REJECTED`, `CANCELLED`, `EXPIRED`). Uses `@Transactional` with `PESSIMISTIC_WRITE` row locks on target machinery/vehicles, individual `booking_approvals` rows per participant and owner, immutable `booking_status_history`, and a scheduled expiry job.

## Frontend Integration

The React client consumes only `VITE_API_BASE_URL` and holds zero backend secrets or API keys. If the backend server is unreachable, the interface explicitly displays a "Backend not connected" banner and never substitutes mock data or fake authentication.
