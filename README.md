# Bibliotheque Demo

Setup Spring Boot inspire de `cm.lao.dionysus.market-place`, mais reduit a un domaine `demo` autonome.

## Structure

- `specs/openapi`: contrat HTTP, templates OpenAPI et generation
- `src/main/java/.../adapter`: points d'entree REST et persistence JPA
- `src/main/java/.../application`: use cases
- `src/main/java/.../domain`: modele metier `demo`
- `src/main/java/.../config`: declaration des beans applicatifs
- `src/main/java/.../common/data`: donnees de demo
- `src/test/java/.../e2e`: structure Cucumber pour `e2eTest`

## Lancer

```bash
./gradlew bootRun
```

## Lancer Avec Docker

```bash
docker compose up --build
```

La configuration Docker passe uniquement par `application.yaml` et les variables d'environnement du compose.

Services exposes:

- application: `http://localhost:8080`
- phpMyAdmin: `http://localhost:8081`
- MySQL: `localhost:3306`

## Tester

```bash
./gradlew test
```

```bash
./gradlew e2eTest
```

## OpenAPI

Le contrat source est dans `specs/openapi/inbound/main.yaml`.

Les interfaces REST et DTO sont generes dans `build/generated/sources/openapi/main`.
