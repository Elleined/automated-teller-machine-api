# AGENTS.md

## Stack & Commands

- **Java:** 25 (toolchain enforced in `build.gradle`)
- **Framework:** Spring Boot 4.2.1 (Gradle 9.9.4 Groovy DSL)
- **Build & Test:**
  - Linux/macOS: `./gradlew build --no-daemon`
  - Windows: `.\gradlew.bat build --no-daemon`
- **Static Analysis:** Error Prone (`4.4.0` / `error_prone_core:2.54.0`) and NullAway (`0.14.4`, `JSpecifyMode=true`) run as `ERROR` on `com.elleined.atmmachineapi` main sources (disabled on tests).

## Architecture & Conventions

- Base package: `com.elleined.atmmachineapi`
- Context path: `/api/v1/ama`
- Layers: `config`, `controller`, `dto`, `exception`, `jwt`, `mapper` (MapStruct), `model` (JPA entities), `populator`, `repository`, `service` (`fee`, `machine`, `transaction`, `user`, `validator`).
- Use constructor injection for Spring beans.
- `CORSConfig` injects `allowed-origins` and `allowed-methods` as `List<String>` from `application.properties` (matching controller methods `GET,POST`).
- `ExceptionController` uses `@RestControllerAdvice` and returns RFC 7807 `ProblemDetail` directly.
- `application.properties` must provide dev-ready `${VAR:default}` fallbacks.

## Critical Invariants & Security

- Never commit `.env` or `mysql.env` files; maintain anonymized templates in `deployment/dev/.env.example` and `deployment/prod/.env.example`.
- All endpoints except `/login/**` and `/register/**` require JWT authentication via `JWTFilter` (stateless session policy).
- Deposit, withdrawal, and peer-to-peer limits and 2% fee rules are enforced by validators (`service/validator/`) and `FeeService`.
- Keep `ALLOWED_ORIGINS` and `ALLOWED_METHODS` comma-separated with no spaces.
- Keep `HEALTH_SHOW_DETAILS` set to `never` in production.

## Testing & Skills

- Test overrides live in `src/test/resources/application.properties`.
- Installed companion skills live under `.agents/skills/`: `java-springboot`, `spring-boot-testing`, `java-junit`, `springboot-security`, `spring-boot-openapi-documentation`.
