# Loan Processing

A multi-service loan-application platform built on Spring Boot 2.7 (Java 8). Customers log in through a Thymeleaf web portal, submit applications that are queued via RabbitMQ, persisted in MySQL, run through a credit-check + underwriting pipeline, and finally announced to a downstream consumer.

## Architecture

```
Browser ──HTTP──► portal:8080 (Thymeleaf)
                  │
                  ├──HTTP──► rest:8081/api/customers
                  └──AMQP──► rabbitmq:5672 → applications.queue
                                                │
                                                ▼
                                         verification (worker)
                                                │ JPA insert (status=CC)
                                                ▼
                                            mysql:3306
                                                ▲
                  processor:8082 /credit-check ──┤  reads CC, writes UW or deletes
                  processor:8082 /underwrite  ──┘  reads UW, deletes, publishes id
                                                │
                                                └──AMQP──► approved.queue
                                                                │
                                                                ▼
                                                        queue-reader (worker)
```

## Running locally

Requires Docker and Docker Compose v2.

```
cp .env.example .env
docker compose up -d --build
```

The first build pulls the Maven and Temurin base images and compiles every module — expect a few minutes on a cold cache. Once the stack is up, the portal is reachable at http://localhost:8080 and each Spring Boot service exposes `/actuator/health`.

| Service | URL |
|---|---|
| Portal (Thymeleaf UI) | http://localhost:8080 |
| REST API | http://localhost:8081 |
| Processor | http://localhost:8082 |
| Verification (actuator only) | http://localhost:8083 |
| Queue reader (actuator only) | http://localhost:8084 |
| RabbitMQ management | http://localhost:15672 |
| MySQL | localhost:3306 |

### End-to-end smoke test

After the stack reports healthy:

```
./scripts/smoke-test.sh
```

The script exercises both the happy path (customer "Garth Lara", credit score 798) and the rejection path (customer "Mark Trujillo", credit score 618) and prints a PASS/FAIL summary.

### Logs and teardown

```
docker compose logs -f portal           # tail one service
docker compose ps                       # container + health status
docker compose down                     # stop containers, keep MySQL volume
docker compose down -v                  # stop and wipe MySQL volume (reseeds schema next run)
```

## Modules

| Module | Description |
|---|---|
| `models` | JPA entities, repositories, and shared message DTOs. |
| `portal` | Thymeleaf web UI for login and application submission. |
| `rest` | Customer lookup and login REST API. |
| `processor` | HTTP-triggered credit-check and underwriting endpoints. |
| `verification` | RabbitMQ listener that persists incoming applications. |
| `queue-reader` | RabbitMQ listener that consumes approved-application notifications. |

## Configuration

All services are configured through environment variables. See [`.env.example`](./.env.example) for the full list.
