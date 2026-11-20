# Blood Donor Finder

A Spring Boot REST API for finding blood donors, managing donor profiles, and connecting people in need of blood with eligible donors.

**Status:** work in progress. Milestone 0 (project setup) is done.

## Tech stack
Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA / Hibernate, PostgreSQL, Liquibase, Docker, Maven, Swagger/OpenAPI

## Run locally
1. Copy `.env.example` to `.env` and set `DB_PASSWORD`.
2. Create the Docker volume once: `docker volume create blood_donor_data`
3. Start the database: `docker compose up -d db`
4. Run the app (for example from IntelliJ) with these environment variables:
    - `DB_URL=jdbc:postgresql://localhost:5432/blood_donor_db`
    - `DB_USERNAME=postgres`
    - `DB_PASSWORD=<your password>`

Liquibase creates the tables automatically at startup.

## Run everything in Docker
```
mvn clean package -DskipTests
docker compose up -d --build
```