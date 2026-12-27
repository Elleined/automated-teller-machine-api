# BRIEF.md

## Purpose & Scope

`atm-machine-api` is a Java 25 / Spring Boot REST API that simulates core ATM machine banking operations: user registration, JWT login, deposits, withdrawals, peer-to-peer transfers, and transaction history queries. It persists state in MySQL via Spring Data JPA and seeds initial users and an application wallet on startup when empty.

## Core Flows & Endpoints

- **Auth:** `POST /login`, `POST /register` (public)
- **Users:** `GET /users/id/{userId}`, `GET /users/uuid/{uuid}`
- **ATM Operations:** `POST /users/deposit`, `POST /users/withdraw`, `POST /users/peer-to-peer/{receiverId}`
- **Transactions:** `GET /users/withdraw-transactions`, `GET /users/deposit-transactions`, `GET /users/receive-money-transactions`, `GET /users/sent-money-transactions`
- **Business Rules:** Minimum 500, maximum 10,000, daily limit 10,000, and 2% fee on deposits, withdrawals, and P2P transfers.

## Key Design Decisions

- Stateless JWT security with BCrypt password encoding and `GrantedAuthorityDefaults("")`.
- Virtual threads enabled (`spring.threads.virtual.enabled=true`).
- Open-in-view disabled (`spring.jpa.open-in-view=false`) with HikariCP pool settings.
- Hardened production Docker Compose runs non-root (`UID:GID`), `read_only: true`, `no-new-privileges:true`, `cap_drop: [ALL]`, `/tmp` tmpfs, resource limits, and JSON log rotation.

## Operations Snapshot

- **Dev:** Port `8090`, copy `deployment/dev/.env.example` to `deployment/dev/.env`, run `ATMMachineApplication` from IDE. Health: `http://localhost:8090/api/v1/ama/actuator/health`. Swagger UI: `http://localhost:8090/api/v1/ama/swagger-ui/index.html`.
- **Prod:** Port `8091`, copy `deployment/prod/.env.example` to `deployment/prod/.env`, run `docker compose pull && docker compose up -d` in `deployment/prod/`.
- **Gotchas:** `JWTService` currently generates a random signing key per restart, invalidating previously issued tokens on restart. `AfterStartUp` seeds data using `userRepository.existsById(1)`.
