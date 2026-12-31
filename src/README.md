# Expense Tracker

A REST API to record and categorize expenses, with monthly reports and budget alerts.

## Tech stack
Java 21, Spring Boot, PostgreSQL, Flyway, Spring Security (JWT), Docker Compose

## Status
- [x] User registration and login (JWT)
- [ ] Categories and expenses
- [ ] Budgets and alerts
- [ ] Monthly report
- [ ] Simple UI

## Getting started
Requirements: JDK 21 and Docker.

1. Copy `.env.example` to `.env`, then set `DB_PASSWORD` and `JWT_SECRET`
   (a Base64 value of at least 32 random bytes, e.g. `openssl rand -base64 32`).
2. Start the database and the application:

```bash
docker compose up -d
./mvnw spring-boot:run      # Windows: .\mvnw.cmd spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui/index.html

## API examples

```http
POST /api/auth/register
Content-Type: application/json

{"email": "test@example.com", "password": "Passw0rd123"}
```

```http
POST /api/auth/login
Content-Type: application/json

{"email": "test@example.com", "password": "Passw0rd123"}
```

## Architecture decisions
- **Layered design** (controller, service, repository): keeps HTTP, business rules and data access separate.
- **PostgreSQL**: relational data with foreign keys and unique constraints.
- **Flyway**: the schema is versioned in Git; Hibernate only validates it.
- **JWT**: stateless authentication with short-lived tokens (15 minutes).
- **Errors** follow RFC 9457 (ProblemDetail).
- **Left out on purpose**: refresh tokens, to keep the scope small.
- **Known limitation**: registration reveals whether an email is already taken; login does not.

## With more time


