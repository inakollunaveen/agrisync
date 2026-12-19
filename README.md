# AgriSync — Cooperative Agricultural Machinery & Transport Optimization

AgriSync coordinates nearby farmers, verified agricultural machinery owners, and transport operators using a **Java 17 (JDK 17 / JDK 21 compatible) + Spring Boot 3.3.5 + MySQL 8 + Flyway** backend and a **React + Vite + Tailwind CSS** frontend.

## Repository Layout

```text
AgriSync/
  backend/             # Java 17, Spring Boot 3.3.5, Maven, Spring Security JWT, Flyway, Dockerfile
  frontend/            # Standalone React + Vite + Tailwind CSS + Axios + Recharts
  .gitignore
  README.md
```

## Environment Variables

Copy the example files before running locally (never commit `.env` files). Secrets live strictly on the backend; the frontend uses only `VITE_API_BASE_URL` (and `VITE_PROXY_TARGET` for local Vite dev proxying).

| Location | Variable | Example / Default | Purpose |
| --- | --- | --- | --- |
| Backend | `PORT` | `8080` | HTTP port bound on `0.0.0.0` |
| Backend | `DB_URL` | `jdbc:mysql://localhost:3306/agrisync?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true` | MySQL 8 JDBC URL (supports cloud SSL flags) |
| Backend | `DB_USERNAME` | `root` | MySQL username |
| Backend | `DB_PASSWORD` | `change_me` | MySQL password |
| Backend | `JWT_SECRET` | `change_me_min_32_chars` | HMAC signing secret (min 32 bytes) |
| Backend | `JWT_EXPIRATION_MS` | `86400000` | JWT validity duration in milliseconds |
| Backend | `ORS_API_KEY` | `your_openrouteservice_key` | OpenRouteService key for backend-only road routing |
| Backend | `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Comma-separated origins or wildcard patterns |
| Backend | `ADMIN_BOOTSTRAP_EMAIL` | *(empty)* | Optional initial `ADMIN` email provisioned at startup |
| Backend | `ADMIN_BOOTSTRAP_PASSWORD` | *(empty)* | Optional initial `ADMIN` password (min 8 chars) |
| Frontend | `VITE_API_BASE_URL` | `http://localhost:8080/api/v1` | Central Axios `baseURL` (`src/api/client.js`) |
| Frontend | `VITE_PROXY_TARGET` | `http://localhost:8080` | Vite dev server proxy target for `/api` |

> **Admin Account Provisioning**: Public registration supports `FARMER`, `MACHINERY_OWNER`, and `VEHICLE_OWNER` only. Set `ADMIN_BOOTSTRAP_EMAIL` and `ADMIN_BOOTSTRAP_PASSWORD` on the backend to provision the initial `ADMIN` account automatically.

## Public Connectivity Endpoints

No JWT required:
- `GET /api/v1/health` → `{ "status": "UP", "db": "UP|DOWN", "time": "..." }`
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /v3/api-docs`
- `GET /swagger-ui.html`
- `GET /actuator/health`

The frontend calls `GET /health` via `ConnectionStatus` on startup, shows a top **"Backend not connected (URL: ...)"** banner with **Retry** when unreachable, displays database status when connected, warns if an HTTPS page points to a non-localhost HTTP backend URL, and exposes diagnostics at `/system-status`.

## Run Locally

### 1. Create MySQL 8 Database
```sql
CREATE DATABASE IF NOT EXISTS agrisync CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Start Backend (Java 17 / 21 + Maven)
```bash
cd backend
cp .env.example .env
set -a && source .env && set +a
mvn spring-boot:run
```
Flyway runs `V1__initial_schema.sql` (27 tables) and `V2__seed_locations_and_roles.sql` (roles, Andhra Pradesh locations, connectivity, and regulated markets) automatically on startup.

Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

### 3. Start Frontend (React + Vite)
```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```
Open `http://localhost:5173` and inspect live connectivity at `http://localhost:5173/system-status`.

## Deploy to Render

### 1. Provision MySQL 8
Create a managed MySQL 8 database (e.g., Aiven, TiDB Cloud, Railway MySQL, or AWS RDS) and record the host, port, database name, username, password, and SSL parameters.

### 2. Backend Service (Render Web Service — Docker)
- **Root Directory**: `backend`
- **Environment**: Docker (`backend/Dockerfile`, multi-stage `maven:3.9-eclipse-temurin-17` build + `eclipse-temurin:17-jre` runtime)
- **Health Check Path**: `/api/v1/health`
- **Environment Variables**:
  - `PORT` (Render injects this automatically; `application.yml` binds `0.0.0.0:${PORT:8080}`)
  - `DB_URL` = `jdbc:mysql://<host>:<port>/<db>?useSSL=true&requireSSL=true&serverTimezone=UTC&allowPublicKeyRetrieval=true`
  - `DB_USERNAME`, `DB_PASSWORD`
  - `JWT_SECRET` (random string >= 32 chars)
  - `JWT_EXPIRATION_MS` = `86400000`
  - `ORS_API_KEY`
  - `CORS_ALLOWED_ORIGINS` = `https://<your-frontend-domain>.onrender.com`
  - `ADMIN_BOOTSTRAP_EMAIL`, `ADMIN_BOOTSTRAP_PASSWORD`

### 3. Frontend Service (Render Static Site)
- **Root Directory**: `frontend`
- **Build Command**: `npm install && npm run build`
- **Publish Directory**: `dist`
- **Rewrite Rule**: `/*` → `/index.html` (for React Router SPA routes)
- **Environment Variables**:
  - `VITE_API_BASE_URL` = `https://<your-backend-service>.onrender.com/api/v1`

## Troubleshooting Connection Errors

| Symptom | Likely Cause | Fix |
| --- | --- | --- |
| Banner: `Backend not connected (URL: ...)` | Backend stopped, wrong port, or wrong `VITE_API_BASE_URL` | Confirm backend is running and `GET <URL>/health` returns JSON; ensure `VITE_API_BASE_URL` ends with `/api/v1`. |
| CORS error in browser console | Frontend origin missing from `CORS_ALLOWED_ORIGINS` | Add the exact frontend origin (e.g., `http://localhost:5173` or `https://app.example.com`) to `CORS_ALLOWED_ORIGINS` and restart the backend. Never combine `*` with credentials. |
| Mixed content warning | HTTPS frontend calling a non-localhost HTTP backend URL | Serve the backend over HTTPS and update `VITE_API_BASE_URL` to start with `https://`. |
| `DB: DOWN` or startup failure | MySQL unreachable, bad credentials, or SSL mismatch | Verify `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, database firewall rules, and `useSSL` / `allowPublicKeyRetrieval` JDBC flags. |
| `401 Unauthorized` on protected routes | Expired/invalid JWT or revoked `token_version` | Sign in again; check `JWT_EXPIRATION_MS` and confirm proxies forward the `Authorization: Bearer <token>` header. |
| OpenRouteService failure | Missing/invalid `ORS_API_KEY` or unconnected village pair | Set a valid `ORS_API_KEY` on the backend and confirm bidirectional road connectivity in Admin → Road Connectivity. |
