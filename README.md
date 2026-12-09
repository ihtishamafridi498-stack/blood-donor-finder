# Blood Donor Finder

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Liquibase-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)

A Spring Boot REST API that connects people who need blood with eligible nearby donors. A requester finds a donor, then picks a nearby hospital for the meetup.

> **Status:** work in progress. Milestones 0 to 5 are complete: project setup, authentication and security, user profiles with the first admin account, donor profiles, hospitals with admin management, and donor search by blood group and distance.

## Features

**Implemented**

- Registration with email or phone, with input cleaning and duplicate checks
- Login with email or phone, returning a JWT access token
- Stateless security with Spring Security, roles `USER` and `ADMIN`, and blocked-account handling
- Own profile management: view profile, update name, email and phone, change password
- First admin account created through a Liquibase changeset
- Donor profiles: blood group, city, availability and location, with a 3-month cooldown after a donation
- Donor search: find available donors by blood group (exact or compatible groups) within a chosen distance, nearest first, with paginated results and approximate distances only
- Hospitals: paginated list with city filter for all users, and full management for admins (create, update, soft delete)
- Hospital seed data (Peshawar and Islamabad) loaded through Liquibase
- BCrypt password hashing and a consistent JSON error format
- Liquibase migrations, Swagger UI with bearer authorization, and Docker Compose setup

**Planned**

- Hospital suggestions around the midpoint between requester and donor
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

Then start the application (for example from IntelliJ) with the environment variables above. Liquibase creates the tables and loads the seed data on startup.

### Run with Docker

```bash
mvn clean package -DskipTests
docker compose up -d --build
```

### First admin account

The changeset `007-seed-first-admin` creates one admin from `ADMIN_EMAIL` and `ADMIN_PASSWORD_HASH` when no admin exists. After the first login, change the password with `PATCH /api/users/me/password`.

### Seed data

The changeset `008-seed-hospitals` adds 8 hospitals: 5 in Peshawar and 3 in Islamabad. Admins can add, edit or deactivate hospitals through the admin endpoints.

## API

Swagger UI: http://localhost:8080/swagger-ui.html

### Authentication and users

| Method | Path | Access | Description |
|--------|---|---|---|
| POST   | `/api/auth/register` | Public | Create an account |
| POST   | `/api/auth/login` | Public | Log in and receive a JWT |
| GET    | `/api/users/me` | Authenticated | View own profile |
| PATCH  | `/api/users/me` | Authenticated | Update own name, email and phone |
| PATCH  | `/api/users/me/password` | Authenticated | Change own password |

### Donor profile

| Method | Path | Access | Description |
|--------|---|---|---|
| POST   | `/api/donors/me` | Authenticated | Create own donor profile with blood group, city and last donation date (409 if one already exists) |
| GET    | `/api/donors/me` | Authenticated | View own donor profile (404 if none) |
| PUT    | `/api/donors/me` | Authenticated | Update own city and last donation date |
| PATCH  | `/api/donors/me/availability` | Authenticated | Set availability; becoming available requires a saved location |
| PUT    | `/api/donors/me/location` | Authenticated | Save own latitude and longitude |

Donor profile endpoints always use the user id from the token, so users can only change their own profile.

### Donor search

| Method | Path | Access | Description |
|--------|---|---|---|
| GET    | `/api/donors/search` | Authenticated | Find donors near a location for a needed blood group, nearest first |

Query parameters:

| Parameter | Required | Default | Rule |
|---|---|---|---|
| `bloodGroup` | Yes | none | The blood group the requester needs |
| `latitude` | Yes | none | Between -90 and 90 |
| `longitude` | Yes | none | Between -180 and 180 |
| `maxDistanceKm` | No | 20 | 1 to 100 |
| `includeCompatible` | No | `true` | `false` searches the exact blood group only |
| `page` | No | 0 | 0 or higher |
| `size` | No | 10 | 1 to 50 |

Each result contains `donorId`, `name`, `bloodGroup`, `city`, `approximateDistanceKm` (rounded to 0.1 km) and `exactMatch` (`true` when the donor has exactly the requested group, `false` when only compatible).

A donor appears in the results only when all of these are true:

- the donor is set as available and has a saved location
- the donor's blood group is the requested one, or can donate to it when `includeCompatible` is `true`
- the donor is outside the 3-month cooldown after a donation
- the donor's account is active
- the donor is not the person searching

The requester does not need a donor profile to search. Phone numbers, emails and exact coordinates are never returned.

**Example: find donors for A+ near Peshawar**

```
GET /api/donors/search?bloodGroup=A_POSITIVE&latitude=34.0151&longitude=71.5249&maxDistanceKm=20
```

### Hospitals

| Method | Path | Access | Description |
|--------|---|---|---|
| GET    | `/api/hospitals?city=&page=&size=` | Authenticated | List active hospitals, sorted by name, optional city filter |
| GET    | `/api/hospitals/{id}` | Authenticated | View one hospital (inactive ones can still be opened by id) |
| GET    | `/api/admin/hospitals?page=&size=` | Admin | List all hospitals, including inactive |
| POST   | `/api/admin/hospitals` | Admin | Add a hospital (409 if it already exists in the city) |
| PUT    | `/api/admin/hospitals/{id}` | Admin | Update a hospital, including its active flag |
| DELETE | `/api/admin/hospitals/{id}` | Admin | Soft delete: sets the hospital inactive |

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
5. Admin endpoints are protected with `@PreAuthorize("hasRole('ADMIN')")`.
6. Donor search takes the searching user from the token and never returns contact details or exact locations.

## Design Decisions

- **Soft delete for hospitals.** Blood requests will reference hospitals, so deleting a row would break request history. A hospital is set inactive instead. Inactive hospitals are hidden from the public list but can still be opened by id, so old requests can show them.
- **Page size is limited** to 1 to 50 and lists have a stable sort order.
- **Text input is normalized** (trimmed, repeated spaces collapsed) before duplicate checks.
- **Distance is calculated in the database.** Donor search uses one native PostgreSQL query with the Haversine formula, so the database sorts by distance and returns only one page. A bounding box (a square around the requester) is checked first, so the exact formula runs only for nearby donors. Ties in distance are ordered by donor id, so pages stay stable.
- **The search query returns exact distances, and the service rounds them.** Rounding inside the query would make the sorting less accurate.
- **Blood group compatibility lives in the `BloodGroup` enum.** The service turns the requested group into a list of allowed donor groups and passes that list to the query, so the SQL stays simple.
- **The cooldown date is prepared in Java.** The 3-month rule is defined in one place, and the query only compares dates.
- **Privacy first.** Search results show a rounded distance and no contact details. Contact details are planned to be shared only after a blood request is accepted.

## Known Limitations

- Tokens issued before a password change stay valid until they expire. Token invalidation is planned for a later version.
- Deactivating a hospital does not change pending blood requests that point to it. This will be handled when blood requests are built.
- The duplicate check for hospitals uses name and city (ignoring case), while the database constraint uses name and address. A conflict that only the database catches returns a generic 409.
- Hospital seed coordinates are approximate.
- Donor search distance is a straight line between two points, not a road distance.
- Donor search does not yet hide users who blocked each other. This will be added together with the block and report feature.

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
- [x] Milestone 3: donor profiles
- [x] Milestone 4: hospitals with admin management and seed data
- [x] Milestone 5: donor search by blood group and distance
- [ ] Next: midpoint hospital suggestions and blood requests