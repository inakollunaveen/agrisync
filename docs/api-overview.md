# AgriSync API Overview

Base URL: `/api/v1`

OpenAPI specification: `/v3/api-docs`  
Interactive Swagger UI: `/swagger-ui.html`

All endpoints return a consistent JSON envelope:

```json
{
  "success": true,
  "message": "OK",
  "data": {},
  "timestamp": "2026-12-18T12:00:00Z"
}
```

Validation and runtime errors return `success: false`, an error message, and optional `fieldErrors` map without exposing stack traces.

## Endpoint Groups

- **Auth (`/auth`)**: `POST /register`, `POST /login`, `POST /logout`, `POST /change-password`, `GET /me`
- **Health (`/health`)**: `GET /health`
- **Profile (`/profile`)**: `GET /profile`, `PUT /profile`
- **Locations (`/locations`)**: `GET /states`, `GET /districts`, `GET /mandals`, `GET /villages`, `GET /connectivity`, `POST /route-distance`, plus admin CRUD routes
- **Markets (`/markets`)**: `GET /markets`, `POST /markets` (ADMIN), `PUT /markets/{id}` (ADMIN)
- **Farms (`/farms`)**: `GET /farms`, `POST /farms`, `GET /farms/{id}`, `PUT /farms/{id}`, `DELETE /farms/{id}`, `GET /farms/nearby`
- **Machinery (`/machinery`)**: `GET /machinery/search`, `GET /machinery/mine`, `POST /machinery`, `PUT /machinery/{id}`, `POST /machinery/{id}/availability`
- **Vehicles (`/vehicles`)**: `GET /vehicles/search`, `GET /vehicles/mine`, `POST /vehicles`, `PUT /vehicles/{id}`, `POST /vehicles/{id}/availability`
- **Requests (`/requests`)**: Machinery and transportation request CRUD
- **Matching & Optimization (`/optimization`)**:
  - `POST /optimization/machinery/match`
  - `POST /optimization/machinery/cooperative-proposal`
  - `POST /optimization/transport/plan`
  - `POST /optimization/transport/cooperative-proposal`
- **Proposals (`/proposals`)**: `GET /proposals`, `GET /proposals/{id}`, `POST /proposals/{id}/convert-to-booking`
- **Bookings (`/bookings`)**: `GET /bookings` (paged/filtered/sorted), `GET /bookings/{id}`, `POST /bookings/direct`, `POST /bookings/{id}/approve`, `POST /bookings/{id}/reject`, `POST /bookings/{id}/status`
- **Notifications (`/notifications`)**: `GET /notifications`, `POST /notifications/{id}/read`, `POST /notifications/read-all`
- **Reviews (`/reviews`)**: `POST /reviews`, `GET /reviews/received`, `GET /reviews/machinery/{id}`
- **Complaints (`/complaints`)**: `POST /complaints`, `GET /complaints/mine`, `GET /complaints` (ADMIN), `POST /complaints/{id}/resolve` (ADMIN)
- **Dashboards (`/dashboard`)**: `GET /dashboard/farmer`, `GET /dashboard/machinery-owner`, `GET /dashboard/vehicle-owner`, `GET /dashboard/admin`, `GET /dashboard/farmer/savings`
- **Admin (`/admin`)**: `GET /admin/users`, `POST /admin/users/{id}/status`, `GET /admin/resources/pending`, `POST /admin/machinery/{id}/verify`, `POST /admin/vehicles/{id}/verify`, `GET /admin/analytics`
