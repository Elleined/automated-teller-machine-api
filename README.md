# atm-machine-api

REST API built with Java 25 and Spring Boot providing core ATM Machine functionalities including registration, JWT authentication, deposits, withdrawals, peer-to-peer transfers, and transaction history.

## Tech Stack

- **Java:** 25 (Eclipse Temurin)
- **Framework:** Spring Boot 4.2.1 (Spring WebMVC, Spring Data JPA, Spring Security, Spring Validation, Spring Boot Actuator)
- **Build Tool:** Gradle 9.9.4 (Groovy DSL, wrapper included)
- **Database:** MySQL 8
- **Authentication:** JWT (`jjwt` 0.13.0)
- **Mapping & Boilerplate:** MapStruct 1.6.3, Lombok 1.18.48
- **API Documentation:** Springdoc OpenAPI 3.3.1 (Swagger UI)
- **Static Analysis:** Error Prone 4.4.0 (`error_prone_core` 2.54.0), NullAway 0.14.4 (JSpecify mode)
- **Containerization:** Docker & Docker Compose

## Prerequisites

- JDK 25
- MySQL 8 (for development runs)
- Docker & Docker Compose (for production deployment)
- Git

The Gradle wrapper (`./gradlew` / `.\gradlew.bat`) is included, so a global Gradle installation is not required.

## Project Structure

```text
.
├── .github/
│   ├── dependabot.yml
│   └── workflows/ci.yml
├── deployment/
│   ├── dev/.env.example
│   └── prod/
│       ├── .env.example
│       └── docker-compose.yaml
├── gradle/wrapper/
├── src/
│   ├── main/java/com/elleined/atmmachineapi/
│   ├── main/resources/application.properties
│   └── test/resources/application.properties
├── build.gradle
├── Dockerfile
├── gradlew
├── gradlew.bat
├── settings.gradle
├── AGENTS.md
└── BRIEF.md
```

> Local `.env` files are gitignored. Copy them from the corresponding `.env.example` files before running.

## Configuration & Environment Variables

### Application Variables

| Variable | Dev Default | Prod Example | Description |
| :--- | :--- | :--- | :--- |
| `PORT` | `8090` | `8091` | HTTP server port |
| `LOG_LEVEL` | `DEBUG` | `INFO` | Logging level for `com.elleined.atmmachineapi` |
| `MYSQL_HOST` | `localhost` | `mysql_server` | MySQL host |
| `MYSQL_PORT` | `3306` | `3306` | MySQL port |
| `MYSQL_DATABASE` | `ama_db` | `ama_db` | MySQL database name |
| `MYSQL_USER` | `root` | `root` | MySQL username |
| `MYSQL_PASSWORD` | `root` | `changeme` | MySQL password (required in prod) |
| `JWT_SECRET_KEY` | Dev Base64 fallback | _(required)_ | Base64-encoded HMAC-SHA256 signing key (required in prod) |
| `EXPIRATION` | `86400000` | `86400000` | JWT access token expiration (ms) |
| `REFRESH_TOKEN_EXPIRATION` | `86400000` | `86400000` | JWT refresh token expiration (ms) |
| `ALLOWED_ORIGINS` | Localhost frontend origins (comma-separated, no spaces) | Same or production frontend URLs | Allowed CORS origins (required in prod) |
| `ALLOWED_METHODS` | `GET,POST` | `GET,POST` | Allowed CORS HTTP methods (comma-separated, no spaces; required in prod) |
| `HEALTH_SHOW_DETAILS` | `always` | `never` | Controls Actuator health endpoint detail exposure |
| `SPRING_OPENAPI_ENABLED` | `true` | `false` | Enables OpenAPI docs and Swagger UI |

### Docker Compose Variables

| Variable | Default | Description |
| :--- | :--- | :--- |
| `IMAGE_TAG` | `latest` | Docker image tag to deploy |
| `CONTAINER_NAME` | `atm-machine-api` | Application container name |
| `NETWORK_NAME` | `prod-atm-machine-api-network` | Docker bridge network name |
| `TZ` | `Asia/Manila` | Container timezone |
| `UID` / `GID` | `1000` / `1000` | Host user/group IDs for non-root read-only container execution |
| `MYSQL_ROOT_PASSWORD` | _(required)_ | Root password for the MySQL container |

## Setup & Running in Development Mode

The application provides dev-ready `${VAR:default}` fallbacks in `src/main/resources/application.properties`.

1. Copy the development environment template:
   - **Linux / macOS:**
     ```bash
     cp deployment/dev/.env.example deployment/dev/.env
     ```
   - **Windows (PowerShell):**
     ```powershell
     Copy-Item deployment\dev\.env.example deployment\dev\.env
     ```
2. Update `deployment/dev/.env` with your local MySQL credentials.
3. Open the project in your IDE, load `deployment/dev/.env` in your Run Configuration, and run `ATMMachineApplication`.
4. Verify the health endpoint:
   ```text
   http://localhost:8090/api/v1/ama/actuator/health
   ```
   Expected response:
   ```json
   {"status":"UP"}
   ```

## Setup & Running in Production Mode (Docker)

1. Navigate to the production deployment folder and create `.env`:
   ```bash
   cd deployment/prod
   cp .env.example .env
   ```
2. Edit `.env` and confirm required/key settings:
   - `ALLOWED_ORIGINS` (comma-separated, no spaces)
   - `MYSQL_HOST`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`
   - `UID` and `GID` (check with `id -u` and `id -g` for non-root `read_only: true` containers)
   - `PORT=8091`
   - `IMAGE_TAG=latest`
   - `SPRING_OPENAPI_ENABLED=false`
3. Pull and start the stack:
   ```bash
   docker compose pull
   docker compose up -d
   ```
4. Check container status and logs:
   ```bash
   docker compose ps
   docker compose logs -f atm-machine-api
   ```
5. Verify the production health endpoint:
   ```text
   http://localhost:8091/api/v1/ama/actuator/health
   ```
   Expected response:
   ```json
   {"status":"UP"}
   ```
6. Day-2 operations:
   - Stop: `docker compose down`
   - Update: `docker compose pull && docker compose up -d`

## Access API Endpoints Easily

- **Swagger UI (Dev):** `http://localhost:8090/api/v1/ama/swagger-ui/index.html`

---

## Code Quality

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/quality_gate?project=Elleined_automated-teller-machine-api)](https://sonarcloud.io/summary/overall?id=Elleined_automated-teller-machine-api)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_automated-teller-machine-api&metric=reliability_rating)](https://sonarcloud.io/summary/overall?id=Elleined_automated-teller-machine-api)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_automated-teller-machine-api&metric=sqale_rating)](https://sonarcloud.io/summary/overall?id=Elleined_automated-teller-machine-api)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_automated-teller-machine-api&metric=security_rating)](https://sonarcloud.io/summary/overall?id=Elleined_automated-teller-machine-api)
