# Restaurant Reservation API

**Live demo:** https://restaurant.davidepinna.dev
(API docs: https://restaurant-reservation-api-x36b.onrender.com/swagger-ui.html)

Note: the free backend sleeps after 15 minutes of inactivity, so the first
request can take about a minute to wake it up.

![Interactive service console](docs/images/service-console.png)

[![CI](https://github.com/davidep994/restaurant-reservation-api/actions/workflows/ci.yml/badge.svg)](https://github.com/davidep994/restaurant-reservation-api/actions/workflows/ci.yml)

A full-stack application for managing table reservations in a restaurant:
guests book a table for a date and time, and the restaurant manages the whole
service — arrivals, no-shows, completed tables, availability and daily
statistics — from an Angular frontend backed by a Spring Boot REST API.

This is a learning and portfolio project. I work in hospitality in Zurich and I
am training as a Java backend developer, so I chose a domain I know from daily
practice: how reservations actually arrive, change and get cancelled during a
service.

## Features

- Create, view, update and cancel reservations, with a full status lifecycle:
CONFIRMED → ARRIVED → COMPLETED, plus CANCELLED and NO_SHOW;
history is kept and hidden from the active list by default
- Two-hour reservation duration with real overlap protection: a table booked
at 20:00 cannot be booked again at 21:00 (409 Conflict)
- Opening hours enforced: lunch bookings 11:00-13:30, dinner 18:00-21:30,
closed on Sundays
- Tables with capacity and fixed zones (WINDOW, TERRACE, INSIDE, BAR);
a booking only fits a table that seats the party
- Table retirement instead of deletion: tables with history are retired and
disappear from the floor, and recreating their number reactivates them
- Table availability check for a date, time and party size, smallest fitting
table first; the booking form only offers free tables
- Search reservations by guest name, filter by date, pagination and sorting
- Daily statistics: covers, reservations, arrived, completed, cancelled
and no-shows
- Request validation and a global exception handler with clean, uniform error
responses
- Layered architecture: controller → service → repository, with request and
response DTOs (entities are never exposed directly)
- Spring Security: public reads, admin role for writes, credentials from
environment variables
- Flyway database migrations with seed tables: a fresh database is created
and populated automatically on first start
- Interactive API documentation with Swagger UI / OpenAPI
- Angular service console with an interactive floor plan: free, booked and
  arriving-soon tables at a glance, click a free table to start a booking,
  plus routed Reservations and Tables pages
- 11 automated tests: service unit tests and MockMvc controller tests
(JUnit 5 + Mockito), run in CI on every push

## Tech stack

- Java 21
- Spring Boot 4 (Spring Web, Spring Data JPA, Bean Validation, Spring Security)
- PostgreSQL 16
- Flyway (database migrations)
- Angular (frontend)
- Cloudflare Workers (frontend hosting and same-origin API proxy)
- Render (backend) and Neon PostgreSQL (database)
- Docker / Docker Compose
- Maven
- springdoc-openapi (Swagger UI)
- JUnit 5 and Mockito
- GitHub Actions (CI)

## How to run

Prerequisites: Docker. For the frontend: Node.js.

1. Start the application and the database:

   ```bash
   docker compose up --build
   ```

2. The API is available at http://localhost:8080, and the interactive
   documentation at http://localhost:8080/swagger-ui.html. On first start,
   Flyway creates the schema and seeds the example tables automatically.

3. Optional: start the Angular frontend:

   ```bash
   cd frontend
   npm install
   ng serve
   ```
    The frontend is available at `http://localhost:4200`.

Database and admin credentials are read from environment variables with local
defaults (see .env.example): DB_URL, DB_USERNAME, DB_PASSWORD,
ADMIN_USERNAME, ADMIN_PASSWORD. Reads are public; writes require the
admin role (local default: admin / admin123).

## API endpoints

| Method | Endpoint                              | Description                          |
|--------|---------------------------------------|--------------------------------------|
| GET    | /api/reservations                     | List reservations (paginated, optional `?date=YYYY-MM-DD` or `?name=...`) |
| GET    | /api/reservations/{id}                | Get one reservation                  |
| POST   | /api/reservations                     | Create a reservation                 |
| PUT    | /api/reservations/{id}                | Update a reservation                 |
| DELETE | /api/reservations/{id}                | Cancel a reservation (soft cancel)   |
| PATCH  | /api/reservations/{id}/status         | Change status (`?status=ARRIVED`)    |
| GET    | /api/reservations/stats               | Daily statistics (`?date=YYYY-MM-DD`) |
| GET    | /api/tables                           | List active tables                   |
| GET    | /api/tables/available                 | Available tables (`?dateTime=...&partySize=...`) |
| POST   | /api/tables                           | Create a table                       |
| PUT    | /api/tables/{id}                      | Update a table                       |
| DELETE | /api/tables/{id}                      | Retire a table                       |

### Example: create a table

```bash
curl -X POST http://localhost:8080/api/tables \
  -H "Content-Type: application/json" \
  -d '{"tableNumber":"T1","capacity":2,"location":"window"}'
```

### Example: create a reservation

```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{"guestName":"Davide Pinna","guestEmail":"davide@example.com","partySize":2,"reservationDateTime":"2026-12-31T20:00:00","tableId":1}'
```

### Example: check table availability

```bash
curl "http://localhost:8080/api/tables/available?dateTime=2026-12-31T21:00:00&partySize=2"
```

## Tests

```bash
./mvnw test
```

## Roadmap

- [x] Project setup with Spring Boot and PostgreSQL in Docker
- [x] Reservation entity and REST endpoints (create, list, get, update, cancel)
- [x] DTOs and validation with clean error responses
- [x] Tables with capacity and double-booking protection
- [x] Service layer with unit tests (JUnit / Mockito)
- [x] Controller tests with MockMvc
- [x] Filter by date, pagination and sorting
- [x] Reservation status with soft cancel
- [x] Table availability check
- [x] OpenAPI documentation with Swagger UI
- [x] Spring Security with admin role
- [x] GitHub Actions CI
- [x] Docker image for the application
- [x] Angular frontend with routed pages
- [x] Visual floor plan
- [x] Two-hour duration with overlap protection
- [x] Opening hours
- [x] Full status lifecycle (arrived, no-show, completed)
- [x] Table zones and retirement
- [x] Guest search and daily statistics
- [x] Flyway migrations with seed data
- [x] Deploy online

## About me

I completed a Java and Spring Boot bootcamp in Spain (Hack a Boss, 196 hours,
2025–2026) and I am now based in Zurich, improving my German and building
backend projects step by step.
