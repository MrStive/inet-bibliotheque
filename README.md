# Library Demo

Spring Boot setup inspired by `cm.lao.dionysus.market-place`, reduced to a standalone `demo` domain.

## Structure

- `specs/openapi`: HTTP contract, OpenAPI templates, and generation
- `src/main/java/.../adapter`: REST entry points and JPA persistence
- `src/main/java/.../application`: use cases
- `src/main/java/.../domain`: `demo` business model
- `src/main/java/.../config`: application bean declarations
- `src/main/java/.../common/data`: demo seed data

## Run

```bash
./gradlew bootRun
```

## Run With Docker

```bash
docker compose up --build
```

Docker configuration is handled only through `application.yaml` and the compose environment variables.

Exposed services:

- application: `http://localhost:8080`
- phpMyAdmin: `http://localhost:8081`
- MySQL: `localhost:3306`

## Test

```bash
./gradlew test
```

## OpenAPI

The source contract is in `specs/openapi/inbound/main.yaml`.

The REST interfaces and DTOs are generated in `build/generated/sources/openapi/main`.
