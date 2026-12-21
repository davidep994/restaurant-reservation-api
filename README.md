Restaurant Reservation API
A REST API for managing table reservations in a restaurant: guests can book a table for a date and time, and the restaurant can view, search and cancel reservations.
This is a learning and portfolio project. I work in hospitality in Zurich and I am training as a Java backend developer, so I chose a domain I know from daily practice: how reservations actually arrive, change and get cancelled during a service.
Status: work in progress (started December 2026). Features are added step by step; see the roadmap below.
Tech stack
Java
Spring Boot (Spring Web, Spring Data JPA, Bean Validation)
PostgreSQL
Docker / Docker Compose
JUnit 5 and Mockito for tests
Maven
Planned features
Create, view, search and cancel reservations
Tables with capacity, so a booking only fits a table that seats the party
Validation: no reservations in the past, party size limits, clear error responses
Double-booking protection for the same table and time slot
Automated tests for the service and controller layers
One-command local setup with Docker Compose
Roadmap
Project setup with Spring Boot and PostgreSQL in Docker
Reservation entity and first REST endpoints (create, list, get, delete)
DTOs and validation with clean error responses
Service layer with unit tests (JUnit / Mockito)
Controller tests with MockMvc
Docker Compose setup and usage examples
Authentication with Spring Security
Simple Angular frontend
About me
I completed a Java and Spring Boot bootcamp in Spain (Hack a Boss, 196 hours, 2025–2026) and I am now based in Zurich, improving my German and building backend projects step by step.
