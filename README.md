# EduTech Platform

Enterprise education management platform monorepo — Java 21, Spring Boot 3.3, Spring Cloud, hexagonal architecture.

**EXE201 2026** | FPT University

## Repository layout

```
edutech-platform/
├── shared/                    # Shared libraries (domain, security, messaging, …)
├── backend/                   # 11 Spring Boot microservices + API Gateway
├── infra/                     # Docker Compose, DB init scripts
└── pom.xml                    # Maven multi-module parent
```

## Port mapping

| Service | Port | Description |
|---------|------|-------------|
| api-gateway | 8080 | Spring Cloud Gateway — routing, JWT, rate limiting |
| service-auth | 8081 | Authentication, JWT, OAuth2, RBAC |
| service-user | 8082 | Student & lecturer profiles |
| service-course | 8083 | Courses, materials, HLS video |
| service-attendance | 8084 | WiFi attendance, geofencing |
| service-exam | 8085 | Exams, anti-cheat, grading |
| service-assignment | 8086 | Assignments, submissions, rubrics |
| service-notification | 8087 | Email, FCM, n8n webhooks |
| service-monitoring | 8088 | Proctoring, WebSocket, violations |
| service-analytics | 8089 | Reports & statistics |
| service-ai | 8090 | EduBot RAG (Spring AI + PgVector) |
| n8n | 5678 | Workflow automation engine |
| PostgreSQL | 5432 | Primary database (pgvector enabled) |
| Redis | 6379 | Cache, sessions, idempotency |
| RabbitMQ | 5672 / 15672 | Async messaging (management UI) |
| Zipkin | 9411 | Distributed tracing |

## Quick Start (5 commands)

Prerequisites: Docker Desktop, Docker Compose v2, JDK 21, Maven 3.9+, `make` (optional).

1. `git clone` and `cd` into `edutech-platform` (this repo).
2. `chmod +x scripts/generate-jwt-keys.sh && ./scripts/generate-jwt-keys.sh`
3. `make dev-infra` — wait until Postgres/Redis/RabbitMQ are healthy.
4. `make run-all` — build and start all services via Docker Compose.
5. Open http://localhost:8080/swagger-ui.html

Smoke-test APIs through the gateway:

```bash
chmod +x scripts/test-apis.sh && ./scripts/test-apis.sh
```

### Swagger URLs

| Service | Direct URL | Via Gateway |
|---------|------------|-------------|
| Gateway (all) | http://localhost:8080/swagger-ui.html | — |
| Auth | http://localhost:8081/swagger-ui.html | — |
| User | http://localhost:8082/swagger-ui.html | — |
| Attendance | http://localhost:8084/swagger-ui.html | — |
| Exam | http://localhost:8085/swagger-ui.html | — |

### RabbitMQ Management UI

http://localhost:15672 — user `edutech` / password `edutech_pass`

### n8n Automation

http://localhost:5678 — user `admin` / password `edutech123`

## Makefile targets

| Target | Description |
|--------|-------------|
| `make dev-infra` | Start Postgres, Redis, RabbitMQ, Zipkin, n8n |
| `make run-all` | `docker compose up --build -d` (full stack) |
| `make run-auth` | Run `service-auth` locally with Maven |
| `make stop` | `docker compose down` |
| `make test` | `mvn test` |
| `make swagger` | Print gateway Swagger URL |
| `make logs SERVICE=api-gateway` | Follow logs (optional service name) |
| `make db-reset` | Remove volumes and restart infra |

## Quick start (Docker Compose manual)

```bash
cd infra
docker compose up -d --build
```

Infrastructure only:

```bash
docker compose -f infra/docker-compose.yml up -d postgres redis rabbitmq zipkin n8n
```

Health checks:

- PostgreSQL: `docker compose -f infra/docker-compose.yml exec postgres pg_isready -U edutech`
- Redis: `docker compose -f infra/docker-compose.yml exec redis redis-cli ping`
- Gateway: http://localhost:8080/actuator/health
- RabbitMQ UI: http://localhost:15672 (user `edutech` / `edutech_pass`)

## Local development setup

### Prerequisites

- **JDK 21** (Eclipse Temurin recommended) — set `JAVA_HOME` to JDK 21 before building
- **Maven 3.9+**
- Docker (for Postgres, Redis, RabbitMQ)

```powershell
# Windows example
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
```

### Build

```bash
# Compile entire monorepo
mvn compile

# Build a single service and its dependencies
mvn package -pl backend/service-auth -am -DskipTests

# Verify shared libraries (CI equivalent)
mvn verify -pl shared/shared-domain,shared/shared-security,shared/shared-messaging,shared/shared-api,shared/shared-observability,shared/shared-test -am
```

### Run a service locally

1. Start infrastructure:

   ```bash
   cd infra && docker compose up -d postgres redis rabbitmq
   ```

2. Run one service (example: auth):

   ```bash
   mvn spring-boot:run -pl backend/service-auth
   ```

3. Open Swagger UI (MVC services): http://localhost:8081/swagger-ui.html

### Environment variables (dev)

Configure in `application-dev.yml` (create per service as needed) or export:

| Variable | Purpose |
|----------|---------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/edutech` |
| `SPRING_DATASOURCE_USERNAME` | `edutech` |
| `SPRING_DATASOURCE_PASSWORD` | `edutech_pass` |
| `SPRING_DATA_REDIS_HOST` | `localhost` |
| `SPRING_RABBITMQ_HOST` | `localhost` |
| `OPENAI_API_KEY` | Required for `service-ai` (Spring AI) |

## Tech stack

- Java 21, Spring Boot 3.3.x, Spring Cloud 2023.0.x
- PostgreSQL 16 + pgvector, Redis 7, RabbitMQ 3.13
- Flyway, MapStruct, Resilience4j, SpringDoc OpenAPI
- Spring AI 1.0.x, JWT (jjwt 0.12.x), Testcontainers
- Zipkin, Prometheus actuator, n8n

## CI

Pull requests run `.github/workflows/pr-check.yml`: JDK 21 → `mvn verify` on shared modules.

## API Gateway

The gateway (port **8080**) provides JWT validation, per-user rate limiting (Redis), campus WiFi checks for exam/attendance routes, circuit breakers, distributed tracing headers (`X-Trace-Id`), and aggregated Swagger UI for all services.
