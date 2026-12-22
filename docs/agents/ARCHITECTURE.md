# Architecture — calitatea-aerului

<!-- graffino-agentic:begin v1 -->
> How this repo is built, generated from the code at backfill and kept current by
> whoever changes the structure. The code wins: when this page is wrong, fix it.
<!-- graffino-agentic:end -->

## Overview
One Node.js project with two programs, a web server and a worker, sharing one PostgreSQL
database. Hosting is open (Q-004). D-013: the web server will be replaced by one in Java
with Spring Boot; the worker stays in Node.js.

## Parts
| Part | Path | Responsibility | Talks to |
|---|---|---|---|
| Web server | `src/server.js` | `/health` (also checks the database) | database |
| Worker | `src/worker.js`, `src/ingest.js` | one independent loop per source (sensors every few minutes, Open-Meteo hourly); saves measurements and writes the journal | sources, database |
| Source adapters | `src/sources/` | one file per source: request + pure function (API response → measurements) | Sensor.Community, Open-Meteo |
| HTTP | `src/http.js` | JSON request: timeout, up to 3 attempts, longer pause each time; no retry on a bad request | — |
| Migrations | `src/migrate.js`, `migrations/` | create the tables; run before web and worker start | database |

## Data flow
Source API → adapter (`fetchMeasurements`) → `saveMeasurements` → `measurements` table, then
one row in `ingestion_runs`, also when it failed. One failing sensor or source does not stop
the others; it is tried again at the next interval. Future hours from Open-Meteo are forecast
and are not saved. Each Open-Meteo request also covers the last 2 days, to fill gaps.

## State and storage
| What | Where | Owner | Notes |
|---|---|---|---|
| `sensors` | PostgreSQL | migrations | the 4 sensors and the Open-Meteo point of D-011 (id 1, chosen by us); `source` supports D-007 |
| `measurements` | PostgreSQL | worker | key: sensor + pollutant + time (UTC), so no duplicates; a changed value replaces the old one and sets `changed_at` (D-012) |
| `ingestion_runs` | PostgreSQL | worker | journal: one row per sensor per run (saved, changed, error) |
| `migrations` | PostgreSQL | `src/migrate.js` | which SQL files have run |

## Configuration
| Name | Where set | Used by | Notes |
|---|---|---|---|
| `POSTGRES_PASSWORD` | `.env` | docker-compose.yml | builds `DATABASE_URL` |
| `DATABASE_URL` | docker-compose.yml | web, worker, migrate | |
| `PORT` | docker-compose.yml | web | |
| `SENSOR_COMMUNITY_BASE_URL` | `.env` | worker | |
| `HTTP_USER_AGENT` | `.env` | worker | required by Sensor.Community |
| `HTTP_TIMEOUT_SECONDS` | `.env` | worker | |
| `INGEST_ENABLED` | `.env` | worker | `true` turns ingest on |
| `INGEST_INTERVAL_MINUTES` | `.env` | worker | 3: the API returns only the last 5 minutes |
| `TEST_DATABASE_URL` | vitest.config.js, CI | tests | that database is wiped by the tests |
<!-- names only, never values -->

## Build, deploy, runtime
Docker Compose locally (AGENTS.md section 2); CI in `.github/workflows/ci.yml`. Deploy is
not decided (Q-004).

## Boundaries
_None yet._ Contracts go in CONTRACTS.md.
