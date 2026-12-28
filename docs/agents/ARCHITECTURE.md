# Architecture — calitatea-aerului

<!-- graffino-agentic:begin v1 -->
> How this repo is built, generated from the code at backfill and kept current by
> whoever changes the structure. The code wins: when this page is wrong, fix it.
<!-- graffino-agentic:end -->

## Overview
Two programs share one PostgreSQL database: a web server in plain Java and a
worker in Node.js (D-017). They never call each other. In production both run on
one server, behind Caddy, which handles HTTPS (D-015).

## Parts
| Part | Path | Responsibility | Talks to |
|---|---|---|---|
| Web server | `server/` | `/health` (also checks the database), `/api/sensors` and the API docs (C-001), `/api/sensors/{id}/averages` (C-002); calculates the averages (D-016); accounts and the admin page (D-014) | database |
| Worker | `src/worker.js`, `src/ingest.js` | one independent loop per source (sensors every few minutes, Open-Meteo hourly); saves measurements and writes the journal | sources, database |
| Source adapters | `src/sources/` | one file per source: request + pure function (API response → measurements) | Sensor.Community, Open-Meteo |
| HTTP | `src/http.js` | JSON request: timeout, up to 3 attempts, longer pause each time; no retry on a bad request | — |
| Migrations | `src/migrate.js`, `migrations/` | create the tables; run before web and worker start | database |

## Data flow
Source API → adapter (`fetchMeasurements`) → `saveMeasurements` → `measurements` table, then
one row in `ingestion_runs`, also when it failed. One failing sensor or source does not stop
the others; it is tried again at the next interval. Future hours from Open-Meteo are forecast
and are not saved. Each Open-Meteo request also covers the last 2 days, to fill gaps.

Browser → `WebServer` → `Routes` → `ApiHandlers` → `SensorRepository` (one SQL query) → JSON.

At start and every 5 minutes the web server calculates the hourly averages:
`measurements` → `AverageRepository.refresh` → `Averages` (the rules, no database) →
`hourly_averages`. It redoes the last 48 hours, because Open-Meteo can change them (D-012).
After a rule change, empty `hourly_averages`; it fills again from `measurements`. The 24-hour
average is calculated from these hours at each request.

Every route in `Routes` states who may use it: everyone, signed-in users or administrators;
`WebServer` checks this and the CSRF code of every form. An address that is not listed gives 404. Sessions are kept in the server's memory, so a restart logs everyone out. A role
changed in the database applies at the next login.

## State and storage
| What | Where | Owner | Notes |
|---|---|---|---|
| `sensors` | PostgreSQL | migrations | the 4 sensors and the Open-Meteo point of D-011 (id 1, chosen by us); `source` supports D-007 |
| `measurements` | PostgreSQL | worker | key: sensor + pollutant + time (UTC), so no duplicates; a changed value replaces the old one and sets `changed_at` (D-012) |
| `ingestion_runs` | PostgreSQL | worker | journal: one row per sensor per run (saved, changed, error) |
| `hourly_averages` | PostgreSQL | web server | one row per sensor, pollutant and finished hour; an empty average means too few data (D-016) |
| `users` | PostgreSQL | web server | email, bcrypt hash and role; nothing else (D-008, D-014) |
| `migrations` | PostgreSQL | `src/migrate.js` | which SQL files have run |

## Configuration
| Name | Where set | Used by | Notes |
|---|---|---|---|
| `POSTGRES_PASSWORD` | `.env` | docker-compose.yml | database password for all programs |
| `DATABASE_URL` | docker-compose.yml | worker, migrate | |
| `DATABASE_JDBC_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` | docker-compose.yml | web | |
| `SENSOR_COMMUNITY_BASE_URL` | `.env` | worker | |
| `HTTP_USER_AGENT` | `.env` | worker | required by Sensor.Community |
| `HTTP_TIMEOUT_SECONDS` | `.env` | worker | |
| `INGEST_ENABLED` | `.env` | worker | `true` turns ingest on |
| `INGEST_INTERVAL_MINUTES` | `.env` | worker | 3: the API returns only the last 5 minutes |
| `TEST_DATABASE_URL` | vitest.config.js, CI | worker tests | they wipe its `public` schema |
| `TEST_JDBC_URL` | TestApp.java, CI | server tests | they wipe its `server_test` schema |
<!-- names only, never values -->

## Build, deploy, runtime
Docker Compose locally (AGENTS.md section 2) and on the server; CI in
`.github/workflows/ci.yml`. Deploy is manual, from `main`: `docs/DEPLOY.md` (D-015).

## Boundaries
C-001 and C-002: the web API (CONTRACTS.md). The worker owns the writes to `measurements` and
`ingestion_runs`; the web server only
reads them. The web server owns `users`, `hourly_averages` and `sensors.active`. The migrations in `migrations/` are the only
place where tables change.
