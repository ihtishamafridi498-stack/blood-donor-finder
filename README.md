🩸 Blood Donor Finder

A Spring Boot REST API for finding blood donors, managing donor profiles, and connecting people in need of blood with eligible donors.


Anyone can use it independently: a requester finds a nearby donor, then picks a nearby hospital for the meetup.

[!NOTE] Status: work in progress. Milestone 0 (project setup) and Milestone 1 (authentication and security) are done.

✨ Features
🟢 Implemented
📝 Registration with email or phone (at least one is required), name and password
🧹 Email and phone are cleaned before saving (trimmed, email lowercased) and checked for duplicates
🔐 Passwords are stored as BCrypt hashes, never in plain text
🔑 Login with email or phone, returning a JWT access token
🛡️ Stateless security with Spring Security and a JWT filter, with roles USER and ADMIN
🚫 Blocked accounts cannot log in
🚨 Consistent error responses for validation errors, business errors, 401 Unauthorized and 403 Forbidden
📘 Swagger UI with bearer token authorization
🗄️ Database migrations with Liquibase (users, donor profiles, hospitals, blood requests, user blocks, user reports)
🐳 Docker Compose setup for the app and PostgreSQL
🟡 Planned
👤 Own profile endpoints (view, update, change password)
🩸 Donor mode (blood group, city, availability, 3-month cooldown after a donation)
📍 Donor search by blood group and distance (approximate distance only, paginated)
🏥 Hospitals and meetup suggestions between requester and donor
📨 Blood requests (accept, decline, cancel, auto-expire) and request history
🚩 Reporting and blocking users, with admin tools
🧪 Unit and integration tests
🧰 Tech stack

Java 21 · Spring Boot 4 · Spring Security (JWT) · Spring Data JPA / Hibernate · PostgreSQL · Liquibase · Docker · Maven · Swagger/OpenAPI

🚀 Getting started
📋 Prerequisites

Java 21, Maven, Docker

⚙️ Configuration

The app reads its settings from environment variables. No secrets are stored in the repository.

🔧 Variable	📄 Description
DB_URL	JDBC URL, for example jdbc:postgresql://localhost:5432/blood_donor_db
DB_USERNAME	Database user, for example postgres
DB_PASSWORD	Database password
JWT_SECRET	Base64 string of at least 32 random bytes, used to sign tokens

Generate a secret with:

bash
openssl rand -base64 32

[!WARNING] Never commit your real .env file. Use .env.example as the template.

💻 Run locally
Copy .env.example to .env and set DB_PASSWORD and JWT_SECRET.
Create the Docker volume once: docker volume create blood_donor_data
Start the database: docker compose up -d db
Run the app (for example from IntelliJ) with these environment variables:
DB_URL=jdbc:postgresql://localhost:5432/blood_donor_db
DB_USERNAME=postgres
DB_PASSWORD=<your password>
JWT_SECRET=<your generated secret>

[!TIP] Liquibase creates the tables automatically at startup.

🐳 Run everything in Docker
bash
mvn clean package -DskipTests
docker compose up -d --build
📘 API documentation

Swagger UI is available at http://localhost:8080/swagger-ui.html once the app is running.

🔗 Endpoints
🧭 Method	📍 Path	🔒 Access	📄 Description
🟢 POST	/api/auth/register	🌐 Public	Create an account (returns 201)
🟢 POST	/api/auth/login	🌐 Public	Log in and get a JWT (returns 200)

[!IMPORTANT] All other endpoints require a valid token. Endpoints under /api/admin/** require the ADMIN role.

🧪 Try it in Swagger
Call POST /api/auth/register:
json
{
"name": "John Doe",
"email": "john.doe@gmail.com",
"password": "John12345"
}
Call POST /api/auth/login:
json
{
"identifier": "john.doe@gmail.com",
"password": "John12345"
}

The response contains the token:

json
{
"accessToken": "<jwt>",
"tokenType": "Bearer",
"expiresIn": 1800
}
Click Authorize, paste the token, and call the protected endpoints.
🔐 How authentication works
The user registers. The password is hashed with BCrypt.
The user logs in with email or phone and password. The server returns a signed JWT with the user id and role.
The client sends the token in the Authorization: Bearer <token> header.
A filter validates the token on every request, loads the user, and rejects blocked accounts.
Spring Security checks the role for protected URLs.
🚨 Error format

Every error uses the same JSON shape:

json
{
"status": 401,
"errorCode": "UNAUTHORIZED",
"message": "Authentication is required to access this resource",
"path": "/api/example",
"timestamp": "2026-11-24T10:00:00Z",
"fieldErrors": []
}

Validation errors list the problems in fieldErrors (field name and message).

🗂️ Project structure

Package-by-layer, under com.afridi.blooddonorfinder:

📦 Package	📄 Contents
config	Security, OpenAPI, JWT properties, JPA auditing
controller	REST controllers
dtos	Request and response records
enums	Roles, statuses, error codes
exceptions	Custom exceptions and the global exception handler
mapper	Entity to DTO mapping
model	JPA entities
repository	Spring Data repositories
security	JWT filter, user details, 401 and 403 handlers
service / serviceimpl	Business logic interfaces and implementations
validation	Custom validation rules
🗺️ Roadmap
[x] ✅ Milestone 0: project setup (Maven, Docker Compose, Liquibase, profiles, Swagger, global exception handler, entities)
[x] ✅ Milestone 1: authentication and security (register, login, JWT, roles)
[ ] 🕒 Milestone 2: user profile endpoints, then donor profiles and the remaining V1 features