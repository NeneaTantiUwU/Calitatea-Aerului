# Architecture — calitatea-aerului

<!-- graffino-agentic:begin v1 -->
> How this repo is built, generated from the code at backfill and kept current by
> whoever changes the structure. The code wins: when this page is wrong, fix it.
<!-- graffino-agentic:end -->

## Overview
One Node.js project with two programs, a web server and a worker, sharing one PostgreSQL
database. Hosting is open (Q-004).

## Parts
| Part | Path | Responsibility | Talks to |
|---|---|---|---|
| Web server | `src/server.js` | `/health` (also checks the database) | database |
| Worker | `src/worker.js`, `src/ingest.js` | every few minutes, fetches each active sensor and saves new measurements | Sensor.Community, database |
| Parser | `src/parse.js` | pure function: API response → measurements | — |
| Migrations | `src/migrate.js`, `migrations/` | create the tables; run before web and worker start | database |

## Data flow
Sensor.Community API → worker (`fetchSensor` → `parseMeasurements` → `saveMeasurements`) →
`measurements` table. One failing sensor does not stop the others; a failed run is logged
and tried again at the next interval.

## State and storage
| What | Where | Owner | Notes |
|---|---|---|---|
| `sensors` | PostgreSQL | migrations | the 4 sensors of D-011; `source` supports D-007 |
| `measurements` | PostgreSQL | worker | key: sensor + pollutant + time (UTC), so duplicates are ignored |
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
