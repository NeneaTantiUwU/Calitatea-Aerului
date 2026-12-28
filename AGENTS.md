# AGENTS.md — calitatea-aerului

<!-- graffino-agentic:begin v1 -->
## How we work here

**Before any work:** `git fetch --all --prune`, then `git pull --ff-only`. Stop on a
non-fast-forward or on uncommitted changes you did not make.

**Always load** (indexes; open the entry, or its topic file, before you rely on it):
`docs/agents/DECISIONS.md`, `docs/agents/PATTERNS.md`,
`docs/agents/CONTRACTS.md`, `docs/agents/OPEN-QUESTIONS.md`, `CONTEXT.md`.

**Load on demand:**

| When | Load |
|---|---|
| You rely on an entry | the entry, or its topic file under `docs/agents/<kind>/` |
| Structural work | `docs/agents/ARCHITECTURE.md` |
| Old code or a past decision needs explaining | `docs/agents/DECISIONS-SUPERSEDED.md`, `PATTERNS-SUPERSEDED.md` (never obeyed) |
| UI work | `docs/design/DESIGN.md`, `docs/design/registry.yaml` |

**Flow:** a change to more than a few lines, or one with a design choice, starts with
`/plan`. The approved plan runs with `/build`. Small fixes go straight to build, with
tests first where tests exist.

### The gate
Ask yourself: **does this change something already approved?**
- **Do, then report:** add a `candidate` pattern; add or answer an open question
  (only with an answer the user gave); write a `Proposed answer` the evidence
  supports (the question stays `investigating` until the user confirms it); fix a
  typo, link or moved path; code that follows the approved entries.
- **Propose and wait:** change, supersede or delete an `approved` pattern or
  decision; promote `candidate → approved`; add a decision; code that contradicts an
  entry. Use this shape, then stop:

```text
PROPOSAL: <add-decision | change | supersede | promote | delete>
- Existing: <ID and what it says, or "none">
- Proposed: <the new rule>
- Why now: <what changed>
- Impact: <files that follow the old rule>
- If approved: <old ID> → superseded-by <new ID> (kept, not deleted)
```
Before you propose, check `docs/agents/REJECTED.md`: never re-propose a rejected item
without new evidence. A rejected proposal is added there with the reason.

### Hard rules
- Build only from `approved` entries. Unanswered means out of scope: record a Q-,
  never invent a value, a requirement or a behaviour.
- Add nothing nobody asked for. Note it as a suggestion instead.
- Build the smallest change that meets the approved criteria, reusing existing code.
  A new abstraction, dependency, configuration option, extension point or broad
  refactor needs a concrete reason today. Never at the cost of tests or error handling.
- Tests first where the repo has tests. Never change what an existing test asserts
  to make code pass; an assertion you think is wrong goes to the user.
- Never write a secret, token, password or personal data into a file, commit or log.
- Never push, tag, release, or deploy without the user's go for that action.
- When you cite past work, label the intent: **replicate** (only for an `approved`
  pattern) or **for awareness only**. History is not a template.
- The code wins over any document. When they disagree, say so and fix the document.
- Report honestly: a failed check is reported with its output; a skipped step is
  named with its reason.

### Ledger rules
- IDs are one sequence per kind in this repo: `D-`, `PATTERN-`, `C-`, `Q-`. Never renumber.
- A provided contract (C-) lives here only; consumers link to it. Changing one is a
  PROPOSAL, and the plan names the consumer files too.
- Superseded entries stay (`status: superseded-by <ID>`) so old code stays explainable.
  Their index lines live in `DECISIONS-SUPERSEDED.md` / `PATTERNS-SUPERSEDED.md`, not
  in the always-loaded indexes; the lint (`--fix`) moves them.
- After any ledger change: `python3 docs/agents/tools/ledger-lint.py --fix` (next free
  ID: `--next D`). It must pass.
- **Confirmed:** when the user confirms an entry in a plan, set `- **Confirmed:** <date>`
  on it. Any edit to an entry removes its Confirmed line.
- A new reusable practice becomes a `candidate` pattern in the same session.
- A settled constraint becomes a decision PROPOSAL in the same session.
<!-- graffino-agentic:end -->

## 1. What this repo is
A web app that shows the current air quality in Cluj-Napoca (scope: `README.md`).
Built so far: the worker that saves measurements from two sources, the database, and
the web server with `/health`, `/api/sensors`, hourly and 24-hour averages (D-016), accounts
with two roles and the admin page.
These pages are unstyled until the design is decided (Q-006). No main screen yet. It runs on
one server, behind Caddy (D-015).

## 2. Stack and commands
Web server: plain Java 25 without a framework, Maven, JUnit. Worker: Node.js 26, Vitest, ESLint. Both use
PostgreSQL 16 and Docker Compose (D-017). Settings come
from `.env`; names and examples are in `.env.example`.

```bash
# install:     npm ci
# build:       docker compose build
# run:         docker compose up -d            # db, migrations, web (localhost:3000), worker
# worker logs: docker compose logs -f worker
# test db:     docker compose up -d --wait db-test   # needed by both test suites
# test worker: npm test
# test server: cd server && ./mvnw verify           # needs JDK 25
# lint:        npm run lint
# screenshot:  not set (Q-005)
```

## 3. Layout
- `server/` — the Java web server: `Routes.java` lists every address and who may use it, `*Handlers` answer, `*Repository` hold the SQL, `Pages` the HTML, `Averages` the calculation rules. API docs: `server/src/main/resources/openapi.json`, by hand.
- `src/` — the worker: `worker.js` (one loop per source), `ingest.js` (saving and journal), `http.js` (request with retries), `migrate.js`, `config.js`.
- `src/sources/` — one adapter per data source: `name` and `fetchMeasurements`.
- `migrations/` — SQL files, run once each, in name order. Never edit one that has run; add a new file.
- `test/` — Vitest; the database tests use the `db-test` service.
- `docs/agents/` — the knowledge ledger (decisions, patterns, contracts, questions, architecture).
- `docs/design/` — design guardrails, tokens, registry, mocks and screenshots.
- `.claude/` — the `/plan` and `/build` skills and the planner/builder agents.

## 4. Rules for this repo
- A new route needs login unless `SecurityConfig` lists it as public (D-014).
- Never put a real person's account in a test or a seed.

## 5. Release
By hand, from `main`: `docs/DEPLOY.md`, then `scripts/smoke.sh` (D-015). Nothing is pushed, tagged or deployed without the user's go.

## 6. Definition of done
- `./mvnw verify` passes in `server/`; compiler warnings fail the build.
- `npm test`, `npm run lint` and `npm audit --audit-level=high` pass; so does CI.
- `docker compose build` passes.
- Screenshots of every changed screen, light and dark, compared with `docs/design/DESIGN.md`.
- New practices recorded as candidate patterns; open points recorded as Q- entries.
