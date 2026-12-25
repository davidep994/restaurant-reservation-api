# Restaurant Reservation API

A REST API for managing table reservations in a restaurant: guests can book a
table for a date and time, and the restaurant can view, search and cancel
reservations.

This is a learning and portfolio project. I work in hospitality in Zurich and I
am training as a Java backend developer, so I chose a domain I know from daily
practice: how reservations actually arrive, change and get cancelled during a
service.

## Features

- Create, view and cancel reservations
- Tables with capacity: a booking only fits a table that seats the party
- Double-booking protection for the same table and time slot (409 Conflict)
- Request validation with clear error responses (400 Bad Request)
- Layered architecture: controller → service → repository
- Unit tests for the service layer (JUnit 5 + Mockito)

## Tech stack

- Java 21
- Spring Boot 4 (Spring Web, Spring Data JPA, Bean Validation)
- PostgreSQL 16
- Docker / Docker Compose
- Maven
- JUnit 5 and Mockito

## How to run

Prerequisites: Java 21 and Docker.

1. Start the database:

   ```bash
   docker compose up -d
   ```

2. Run the application:

   ```bash
   ./mvnw spring-boot:run
   ```

   On Windows: `.\mvnw.cmd spring-boot:run`

3. The API is available at `http://localhost:8080`.

Database credentials are read from environment variables with local defaults
(see `.env.example`): `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

## API endpoints

| Method | Endpoint               | Description              |
|--------|------------------------|--------------------------|
| GET    | /api/reservations      | List all reservations    |
| GET    | /api/reservations/{id} | Get one reservation      |
| POST   | /api/reservations      | Create a reservation     |
| DELETE | /api/reservations/{id} | Cancel a reservation     |
| GET    | /api/tables            | List all tables          |
| POST   | /api/tables            | Create a table           |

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

## Tests

```bash
./mvnw test
```

## Roadmap

- [x] Project setup with Spring Boot and PostgreSQL in Docker
- [x] Reservation entity and REST endpoints (create, list, get, delete)
- [x] DTOs and validation with clean error responses
- [x] Tables with capacity and double-booking protection
- [x] Service layer with unit tests (JUnit / Mockito)
- [ ] Controller tests with MockMvc
- [ ] Authentication with Spring Security
- [ ] Simple Angular frontend

## About me

I completed a Java and Spring Boot bootcamp in Spain (Hack a Boss, 196 hours,
2025–2026) and I am now based in Zurich, improving my German and building
backend projects step by step.