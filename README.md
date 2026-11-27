# Blood Donor Finder

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Liquibase-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)

A Spring Boot REST API that connects people who need blood with eligible nearby donors. A requester finds a donor, then picks a nearby hospital for the meetup.

> **Status:** work in progress. Milestones 0 to 2 are complete: project setup, authentication and security, and user profile endpoints with the first admin account.

## Features

**Implemented**

- Registration with email or phone, with input cleaning and duplicate checks
- Login with email or phone, returning a JWT access token
- Stateless security with Spring Security, roles `USER` and `ADMIN`, and blocked-account handling
- Own profile management: view profile, update name, email and phone, change password
- First admin account created through a Liquibase changeset
- BCrypt password hashing and a consistent JSON error format
- Liquibase migrations, Swagger UI with bearer authorization, and Docker Compose setup

**Planned**

- Donor profiles (blood group, city, availability, 3-month cooldown)
- Donor search by blood group and approximate distance
- Hospitals and meetup suggestions
- Blood requests (accept, decline, cancel, auto-expire) and history
- User reports, blocking and admin tools
- Unit and integration tests

## Tech Stack

Java 21 · Spring Boot 4 · Spring Security (JWT) · Spring Data JPA · PostgreSQL · Liquibase · Docker · Maven · Swagger/OpenAPI

## Getting Started

### Prerequisites

Java 21, Maven and Docker.

### Configuration

Settings are read from environment variables. No secrets are stored in the repository. Copy `.env.example` to `.env` and fill in the values.

| Variable | Description |
|---|---|
| `DB_URL` | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/blood_donor_db` |
| `DB_USERNAME` | Database user |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | Base64 string of at least 32 random bytes (`openssl rand -base64 32`) |
| `ADMIN_EMAIL` | Email of the first admin account |
| `ADMIN_PASSWORD_HASH` | BCrypt hash of the admin password (not the plain password) |

> The BCrypt hash contains `$` characters, so wrap it in single quotes in `.env`.

### Run locally

```bash
docker volume create blood_donor_data   # once
docker compose up -d db
```

Then start the application (for example from IntelliJ) with the environment variables above. Liquibase creates the tables on startup.

### Run with Docker

```bash
mvn clean package -DskipTests
docker compose up -d --build
```

### First admin account

The changeset `007-seed-first-admin` creates one admin from `ADMIN_EMAIL` and `ADMIN_PASSWORD_HASH` when no admin exists. After the first login, change the password with `PATCH /api/users/me/password`.

## API

Swagger UI: http://localhost:8080/swagger-ui.html

| Method | Path | Access | Description |
|--------|---|---|---|
| POST   | `/api/auth/register` | Public | Create an account |
| POST   | `/api/auth/login` | Public | Log in and receive a JWT |
| GET    | `/api/users/me` | Authenticated | View own profile |
| PATCH  | `/api/users/me` | Authenticated | Update own name, email and phone |
| PATCH  | `/api/users/me/password` | Authenticated | Change own password |

All endpoints except register and login require a valid token. Endpoints under `/api/admin/**` require the `ADMIN` role.

**Example: log in and call a protected endpoint**

```json
POST /api/auth/login
{ "identifier": "john.doe@gmail.com", "password": "John12345" }
```

```json
{ "accessToken": "<jwt>", "tokenType": "Bearer", "expiresIn": 1800 }
```

Send the token as `Authorization: Bearer <jwt>`, or paste it into **Authorize** in Swagger UI.

## Security

1. Passwords are hashed with BCrypt.
2. Login returns a signed JWT containing the user id and role.
3. A filter validates the token on every request and rejects blocked accounts.
4. Own-account endpoints take the user id from the validated token, never from the request, so users can only access their own data.

Known limitation: tokens issued before a password change stay valid until they expire. Token invalidation is planned for a later version.

## Error Format

All errors share one JSON shape. Validation problems are listed in `fieldErrors`.

```json
{
  "status": 401,
  "errorCode": "UNAUTHORIZED",
  "message": "Authentication is required to access this resource",
  "path": "/api/example",
  "timestamp": "2026-11-24T10:00:00Z",
  "fieldErrors": []
}
```

## Project Structure

Package-by-layer under `com.afridi.blooddonorfinder`: `config`, `controller`, `dtos`, `enums`, `exceptions`, `mapper`, `model`, `repository`, `security`, `service`, `serviceimpl`, `validation`.

## Roadmap

- [x] Milestone 0: project setup
- [x] Milestone 1: authentication and security
- [x] Milestone 2: user profile endpoints and first admin account
- [ ] Next: donor profiles and the remaining V1 features