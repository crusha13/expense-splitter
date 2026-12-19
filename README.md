# Expense Splitter

Track shared costs in groups and settle up with as few payments as possible.
Built with Spring Boot, Postgres and React.

**Status:** in development (spec complete, backend not started)

## Documentation
- [Specification](docs/SPEC.md)
- [Design decisions](docs/DECISIONS.md)

## Tech stack
Java 25, Spring Boot, Gradle, Postgres, Spring Security, JPA, Flyway, JWT, React

## Architecture
![Database schema](docs/schema.svg)

## Running locally
1. Copy `.env.example` to `.env` and set variables
2. Run `docker compose up -d`
3. Stop with `docker compose down` (add `-v` to wipe data)
4. `./gradlew bootRun` in terminal from `backend/` (`.env` should be loaded via `spring.config.import`
in `backend/src/main/resources/application.yaml`)

### Running the tests (optional)
Run `./gradlew test` from `backend/`. Make sure Docker is running for Testcontainers tests to pass.