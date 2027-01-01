# Expense Tracker

A REST API to record and categorize expenses.

## Tech stack
Java 21, Spring Boot, PostgreSQL, Flyway, Spring Security (JWT), Docker Compose, Testcontainers

## Features
- Registration and login with BCrypt and short-lived JWT
- Categories per user
- Create, read, update and delete expenses
- Idempotent expense creation
- Integration tests for authentication, ownership and idempotency

## Getting started
Requirements: JDK 21 and Docker.

1. Copy `.env.example` to `.env`, then set `DB_PASSWORD` and `JWT_SECRET`
   (a Base64 value of at least 32 random bytes, e.g. `openssl rand -base64 32`).
2. Run:

```bash
docker compose up -d
./mvnw spring-boot:run      # Windows: .\mvnw.cmd spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui/index.html

Run the tests (Docker must be running): `./mvnw verify`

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

All other requests need the token from login:

```
POST /api/categories
Authorization: Bearer <token>
Content-Type: application/json

{"name": "Coffee"}
```

```
POST /api/expenses
Authorization: Bearer <token>
Idempotency-Key: 7f3c2a10-coffee-1
Content-Type: application/json

{"categoryId": 1, "amount": 4.50, "description": "Latte", "spentAt": "2027-01-01"}
```

## Architecture decisions
- **Layered design** (controller, service, repository): keeps HTTP, business rules and data access separate.
- **PostgreSQL**: relational data with foreign keys and unique constraints.
- **Flyway**: the schema is versioned in Git; Hibernate only validates it.
- **JWT**: stateless authentication with short-lived tokens (15 minutes).
- **Money** is `BigDecimal` in Java and `DECIMAL` in the database.
- **Ownership**: expenses are looked up by id and user id, and a composite foreign key blocks using another user's category.
- **Idempotency**: a unique constraint on (user,key) protects against concurrent duplicate requests.
- **Hard delete**: simpler queries; no audit history is required.A category with expenses or budgets cannot be deleted.
- **Errors** follow RFC 9457 (ProblemDetail).
- **Left out on purpose**: refresh tokens, to keep the scope small.
- **Known limitation**: registration reveals whether an email is already taken; login does not.

## Roadmap
- Monthly report aggregated in SQL with GROUP BY
- Budget limits and custom alerts (the table already exists)
- Refresh tokens, Rate limiting on login
- Pagination and CI pipeline
- Simple UI