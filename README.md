# Feature Toggle Service

A production-style feature flag service built with Spring Boot. It exposes a REST API for
managing feature flags and evaluating them per user, including percentage-based rollouts that
are deterministic: a given user always receives the same decision for a given flag, so a
gradual rollout stays stable as it widens. Schema is owned by Flyway migrations and the JPA
mappings are validated against that schema at startup.

## Tech stack

- Java 21, Spring Boot 3.3
- Spring Web (REST), Spring Data JPA (Hibernate)
- MySQL 8, Flyway migrations (`ddl-auto: validate`)
- Bean Validation (jakarta.validation)
- Spring Boot Actuator (health endpoint)
- JUnit 5, Mockito, MockMvc (`@WebMvcTest`)
- Maven (wrapper included), Docker, Docker Compose
- Angular 19 admin UI (`ui/`), standalone components, RxJS, reactive forms

## Quick start (Docker Compose)

This is the primary path. It builds the application image, starts MySQL, waits for it to become
healthy, runs the Flyway migrations, and starts the API on port 8080.

```bash
docker compose up --build
```

Once it is running:

```bash
curl http://localhost:8080/actuator/health
curl "http://localhost:8080/api/flags?size=10"
```

Three sample flags are seeded by migration `V2`:

| flag_key       | enabled | rollout_percentage |
| -------------- | ------- | ------------------ |
| `new-checkout` | true    | 100                |
| `beta-search`  | true    | 25                 |
| `dark-mode`    | false   | 100                |

Stop the stack and remove its data volume with:

```bash
docker compose down -v
```

## Running the app locally

The application reads its datasource from environment variables and defaults to the MySQL that
Compose manages (published on `localhost:3306`). Start only the database, then run the app from
your machine:

```bash
docker compose up -d mysql
./mvnw spring-boot:run
```

The defaults in `application.yml` (`jdbc:mysql://localhost:3306/feature_flags`, user `feature`,
password `feature`) match the Compose MySQL, so no extra configuration is needed.

## Admin UI

An Angular admin dashboard lives in [`ui/`](ui/). It lists flags, and supports create, edit,
toggle, delete, and evaluate, all against the same REST API described below. It is a separate
app from the Spring Boot service and talks to it over HTTP, so the backend must already be
running (either via Docker Compose or `./mvnw spring-boot:run`) before you start it.

```bash
cd ui
npm install
npm start
```

This opens on `http://localhost:4200`. The dev server proxies `/api` and `/actuator` requests to
`http://localhost:8080` (see `ui/proxy.conf.json`), so no CORS configuration is needed on the
backend.

## Running the tests

```bash
./mvnw test
```

The suite does not require a running database. Service logic is covered with JUnit 5 and Mockito,
and the web layer is covered with `@WebMvcTest` and MockMvc against a mocked service.

## API reference

Base path: `/api/flags`

| Method | Path                             | Description                          | Success | Errors        |
| ------ | -------------------------------- | ------------------------------------ | ------- | ------------- |
| POST   | `/api/flags`                     | Create a flag                        | 201     | 400, 409      |
| GET    | `/api/flags`                     | List flags (Spring `Pageable`)       | 200     |               |
| GET    | `/api/flags/{key}`               | Get a flag by key                    | 200     | 404           |
| PUT    | `/api/flags/{key}`               | Update name/description/enabled/rollout | 200  | 400, 404      |
| DELETE | `/api/flags/{key}`               | Delete a flag                        | 204     | 404           |
| PATCH  | `/api/flags/{key}/toggle`        | Flip the enabled state               | 200     | 404           |
| GET    | `/api/flags/{key}/evaluate`      | Evaluate a flag for a user           | 200     | 400, 404      |
| GET    | `/actuator/health`               | Liveness/health check                | 200     |               |

### Evaluation result

`GET /api/flags/{key}/evaluate?userId=abc` returns:

```json
{ "flagKey": "beta-search", "enabled": true, "reason": "ROLLOUT_INCLUDED" }
```

`reason` is one of:

- `DISABLED`: the flag is turned off.
- `ENABLED`: the flag is on at 100 percent rollout.
- `ROLLOUT_INCLUDED`: the flag is on, partially rolled out, and this user is inside the rollout.
- `ROLLOUT_EXCLUDED`: the flag is on, partially rolled out, and this user is outside the rollout.

A `userId` is required only when the flag is partially rolled out (rollout below 100). Omitting it
in that case returns `400`.

### Error shape

All 400, 404, and 409 responses share one JSON shape:

```json
{
  "timestamp": "2026-07-15T07:01:34.24",
  "status": 400,
  "error": "Bad Request",
  "message": "rolloutPercentage: must be less than or equal to 100",
  "path": "/api/flags"
}
```

## Example requests

Create a flag:

```bash
curl -X POST http://localhost:8080/api/flags \
  -H "Content-Type: application/json" \
  -d '{"flagKey":"promo-banner","name":"Promo Banner","description":"Holiday promo","enabled":true,"rolloutPercentage":50}'
```

Toggle a flag on or off:

```bash
curl -X PATCH http://localhost:8080/api/flags/dark-mode/toggle
```

Evaluate the 25 percent rollout flag for two different users. The decision is stable per user, so
these return opposite results every time:

```bash
# "carol" falls in bucket 0, which is below 25, so the flag is on:
curl "http://localhost:8080/api/flags/beta-search/evaluate?userId=carol"
# {"flagKey":"beta-search","enabled":true,"reason":"ROLLOUT_INCLUDED"}

# "user-1" falls in bucket 62, which is above 25, so the flag is off:
curl "http://localhost:8080/api/flags/beta-search/evaluate?userId=user-1"
# {"flagKey":"beta-search","enabled":false,"reason":"ROLLOUT_EXCLUDED"}
```

## Deterministic bucketing

Partial rollouts assign each user to a fixed bucket in the range 0 to 99:

```
bucket = Math.abs((userId + ":" + flagKey).hashCode()) % 100
```

A user is included when `bucket < rolloutPercentage`. Two properties follow from this design:

1. Stability: the bucket is a pure function of `userId` and `flagKey`, so repeated evaluations
   always return the same result for the same user. Widening a rollout from 25 to 50 only adds
   users; it never flips someone who was already included back out.
2. Per-flag independence: mixing the `flagKey` into the hash means a user's bucket differs from
   one flag to the next, so a single user is not always in the low buckets across every flag.

Because the decision is computed from the hash rather than stored, the service holds no per-user
state and no extra reads are needed to evaluate a flag.
