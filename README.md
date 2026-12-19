# HabitStreak

The backend for HabitStreak, an iPhone app for daily habits: tick a habit off each day and watch the streak grow.
A Java (Spring Boot) REST API backed by PostgreSQL. It runs on one Mac for a single user, with no accounts.
The iOS app lives in [kumin/HabitStreak-ios](https://github.com/kumin/HabitStreak-ios).

- Tickets: JIJI-4121 (parent) to JIJI-4135, on the HabitStreak dashboard in Jiji

## Layout

| Folder | What |
|---|---|
| `src/`, `pom.xml` | Spring Boot 4.2 API, Java 25, Maven, Flyway migrations (`src/main/resources/db/migration`) |
| `scripts/` | `db.sh` (dev database), `backend.sh` (run the API), `test.sh` (tests) |

## Requirements

- Java 25+ and Maven
- Docker or Podman (on this Mac `docker` is Podman). It's needed for the dev database and the backend tests.

## Run the backend

```bash
scripts/db.sh         # Postgres 17 on 127.0.0.1:5433; first run writes a random password to .env
scripts/backend.sh    # API on http://127.0.0.1:8080 (loads .env)
```

Try it:

```bash
curl -s 'localhost:8080/api/habits?today=2026-12-11'
curl -s -X POST 'localhost:8080/api/habits?today=2026-12-11' \
  -H 'Content-Type: application/json' -d '{"name":"Read","emoji":"📚"}'
# use the "id" from the POST response
curl -s -X PUT 'localhost:8080/api/habits/<id>/completions/2026-12-11?today=2026-12-11'
```

The server listens on 127.0.0.1 only, because the API has no authentication.
The database password is never committed: it lives in the git-ignored `.env`.

## API

Base URL `http://localhost:8080/api`. Dates are `yyyy-MM-dd`, and the client sends `today` so streaks follow the phone's calendar.

| Method & path | Success | Errors |
|---|---|---|
| `GET /habits?today=…` | 200, habits in creation order with `doneToday`, `currentStreak`, `bestStreak`, `lastSevenDays` | 400 if `today` is missing or invalid |
| `POST /habits?today=…` with `{"name","emoji"}` | 201 + `Location` | 400 naming the field (name blank or over 40 chars, emoji missing or over 16) |
| `PUT /habits/{id}/completions/{date}?today=…` | 200, habit (safe to repeat) | 404, 400 |
| `DELETE /habits/{id}/completions/{date}?today=…` | 200, habit (safe to repeat) | 404, 400 |
| `DELETE /habits/{id}` | 204 | 404, 400 |

Habit ids are UUIDv7 strings, for example `019b2a7e-5c1d-7a3e-9f10-3b6c2d8e4a11`. A malformed id returns 400.

Errors are problem JSON (`application/problem+json`), for example `{"status":400,"detail":"name: must not be blank","errors":{"name":"must not be blank"}}`.

## Tests

```bash
scripts/test.sh        # unit tests + API tests against Postgres in Testcontainers
```

`scripts/test.sh` points Testcontainers at the Podman socket and disables Ryuk, which needs a socket mount that rootless Podman doesn't allow.
