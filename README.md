# Viaduct Blogging App

A full-stack blogging application with a Java/Kotlin Viaduct GraphQL backend and a React/TypeScript frontend.

The backend uses Viaduct **4.0.0-rc.1-SNAPSHOT**, Java **25**, Kotlin **2.3.21**, and the Gradle **9.3.1** wrapper.
Viaduct's settings plugin version in `gradle.properties` must match the version in
`gradle/libs.versions.toml`, which also aligns the application/module plugins, API, runtime, and test fixtures.
See [Viaduct 3 upgrade notes](VIADUCT_3_UPGRADE.md) for compatibility changes and recommended follow-ups.
The Java analytics tenant extends Kotlin-owned posts with view counts, read time, and
mixed-type trending. See [the implemented Java migration](JAVA_MODULE_MIGRATION_PLAN.md)
for the module boundaries and an example query.

## Requirements

- Java JDK 25 (used to compile, test, and run all backend modules)
- Node.js + npm
- `jq` — used by API tests and GraphQL schema checks to read JSON responses
- (Optional) Podman + `podman compose` — for containerised deployment
- (Optional) `psql` — only needed to run `seed-database.sh` manually
- (Optional) Ollama — for AI features (rephrase, content suggestions)

Set `JAVA_HOME` to your JDK 25 installation. On macOS, after installing a JDK:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
export PATH="$JAVA_HOME/bin:$PATH"
```

Gradle selects Java 25 for compilation, tests, and the application. Kotlin projects
share the toolchain convention; the Java analytics tenant declares it explicitly.

## Quick Start

```bash
./start.sh
```

Then open **http://localhost:5173** in your browser.

> **AI features** (rephrase, content suggestions) require Ollama to be installed — see [Ollama Setup](#ollama-setup) below. The app runs fine without it; the AI controls simply become unavailable.

---

## Ollama Setup

[Ollama](https://ollama.com) runs LLMs locally and powers the AI features in the app: rephrasing blog post content in different tones, and suggesting the next item on a checklist. Without it the app works normally — the rephrase controls stay visible but disabled with an "Ollama offline" label, and the checklist "✨ Suggest" button is hidden entirely.

### Install

**macOS (Homebrew):**
```bash
brew install ollama
```

**macOS (app):** Download from **https://ollama.com/download** and drag to Applications.

**Linux:**
```bash
curl -fsSL https://ollama.com/install.sh | sh
```

### Pull the required models

```bash
ollama pull llama3.2           # chat model — used for rephrase
ollama pull nomic-embed-text   # embedding model — used for recommendations
```

> **Note:** `start.sh` pulls these automatically on first run if they are not already present, so you can skip this step.

### Verify Ollama is working

```bash
ollama list                    # should show llama3.2 and nomic-embed-text
curl http://localhost:11434/api/tags   # should return JSON with the model list
```

### Environment variables

| Variable | Default | Description |
|---|---|---|
| `OLLAMA_BASE_URL` | `http://localhost:11434` | Ollama server URL (override if running remotely) |
| `OLLAMA_CHAT_MODEL` | `llama3.2` | Model used for rephrase and suggestions |
| `OLLAMA_EMBEDDING_MODEL` | `nomic-embed-text` | Model used for embeddings |

> **Containerised deployment:** When using `start-containers.sh`, Ollama runs as a container automatically — no local install needed. The models are pulled inside the container on first run.

---

## Shell Scripts

### `start.sh` — local development

Builds the backend, installs frontend dependencies (if missing), then starts both servers in the background. If [Ollama](#ollama-setup) is installed, it also starts `ollama serve` (if not already running) and pulls the required models on first run. Logs stream to `server.log`, `frontend-dev.log`, and (if Ollama was started by the script) `ollama.log`. Press **Ctrl+C** to stop everything cleanly.

```
Backend:  http://localhost:8080
  GraphQL:    http://localhost:8080/graphql
  GraphiQL:   http://localhost:8080/graphiql?path=/graphql
  Auth:       http://localhost:8080/auth/*
  Health:     http://localhost:8080/health
  AI Health:  http://localhost:8080/health/ai
  Metrics:    http://localhost:8080/metrics
Frontend: http://localhost:5173
Ollama:   http://localhost:11434  (if installed)
```

### `start-containers.sh` — containerised deployment

Runs the full stack (PostgreSQL + Ollama + backend + frontend) in containers via Podman Compose. On first run it pulls the PostgreSQL and Ollama base images (~1.5 GB for Ollama), builds the Gradle distribution (`installDist`), builds both application images, starts all four services, waits for them to be healthy, pulls the Ollama models, then seeds the database with sample data. Ctrl+C shuts everything down cleanly.

> **First run takes a while.** The base-image pull happens before the health check starts, so a slow download can't trip the timeout. The backend wait allows 10 minutes by default — override with `BACKEND_TIMEOUT_SECS` if your machine needs longer.

**Prerequisites:** Podman must be installed and its VM must be running (`podman machine start`). The script will start the VM automatically if it is stopped. `psql` is required only if you run `seed-database.sh` manually — the startup script handles seeding automatically.

#### First-time setup

```bash
cp .env.example .env
# Edit .env — set strong values for POSTGRES_PASSWORD and JWT_SECRET
```

| Variable | Default | Notes |
|---|---|---|
| `POSTGRES_DB` | `blog` | Database name |
| `POSTGRES_USER` | `blog` | Database user |
| `POSTGRES_PASSWORD` | *(required)* | Set a strong password |
| `JWT_SECRET` | *(required)* | Set a random secret for signing JWTs |
| `CORS_ORIGIN` | `localhost:5173` | Allowed CORS origin for the backend |

> **Note:** `VITE_API_URL` (`http://localhost:8080`) is baked into the frontend JS bundle at image build time. If you expose the backend on a different host or port, rebuild the frontend image with `--build-arg VITE_API_URL=<url>`.

#### Start everything

```bash
./start-containers.sh
```

Once healthy, services are available at:

| Service | URL |
|---|---|
| Frontend | http://localhost:5173 |
| Backend / GraphQL | http://localhost:8080/graphql |
| GraphiQL | http://localhost:8080/graphiql?path=/graphql |
| Health check | http://localhost:8080/health |
| Prometheus metrics | http://localhost:8080/metrics |
| PostgreSQL | localhost:5432 |

#### Viewing logs

```bash
tail -f docker-compose.log          # all container output
docker compose logs -f app          # backend only
docker compose logs -f frontend     # frontend only
```

#### Rebuilding after code changes

```bash
./gradlew installDist -x test       # rebuild the backend distribution
docker compose up --build app       # rebuild and restart the backend container only
docker compose up --build frontend  # rebuild and restart the frontend container only
```

#### Stopping

Ctrl+C in the `start-containers.sh` terminal calls `docker compose down` automatically. To stop without the script:

```bash
docker compose down           # stop and remove containers (data volume is preserved)
docker compose down -v        # also remove the postgres data volume (wipes the database)
```

### `e2e.sh` — full browser E2E test suite

Starts the backend and frontend, waits for them to be ready, runs the full Playwright test suite across Chromium, Firefox, and WebKit, then shuts everything down. Suitable for CI and pre-push checks.

```bash
./e2e.sh
```

### `query-tests.sh` — API E2E tests

Runs curl-based tests against the GraphQL and auth endpoints. Starts its own backend on a free port against a throwaway SQLite database, then shuts it down — so it needs nothing running beforehand and will not touch your development data.

```bash
./query-tests.sh
```

### `schema-check.sh` — public GraphQL schema snapshot

Builds and starts an isolated backend, introspects its public schema, and compares it with
`schema/public-schema.snapshot`. CI runs this check to catch accidental changes to the API
after module merging and scope filtering.

```bash
./schema-check.sh                 # fail if the public schema changed
./schema-check.sh --update        # refresh after an intentional schema change
```

Review and commit the snapshot diff when updating it.

The Bash helper `schema-normalize.sh` uses `jq` to turn introspection JSON into sorted text,
so field ordering does not cause snapshot changes. You can also use it on a saved response:

```bash
./schema-normalize.sh < introspection.json
bash schema-normalize-test.sh     # focused normalizer tests; no server needed
```

The snapshot records type kinds, field return types (including lists and nullability),
input field names, and enum values. It does not record arguments, input field types,
defaults, directives, or interface/union relationships.

### `seed-database.sh` — populate the database

Inserts sample data into the PostgreSQL database. The app must have been started at least once so the schema exists (it is created automatically on startup). Connection is configured via environment variables (defaults match `.env.example`):

```bash
# When running via start-containers.sh, this is called automatically.
# To run manually against the docker-compose postgres container:
source .env
PGHOST=localhost PGPORT=5432 \
    PGDATABASE="${POSTGRES_DB}" PGUSER="${POSTGRES_USER}" PGPASSWORD="${POSTGRES_PASSWORD}" \
    ./seed-database.sh
```

Creates:
- **5 users** — `alice`, `bob`, `charlie`, `admin` (password `password123`; `admin` has admin privileges) and `e2e_admin` (password `e2eAdminPass1`)
- **15 blog posts** — 12 published (4 per regular user, with rich HTML content) and 3 drafts, one per regular user
- **4 checklists** — 3 published (4, 7 and 9 items) and 1 draft (3 items)
- **17 comments** and **22 likes** spread across posts
- **9 post-view rows**, so `trending` has something to rank

Drafts are visible only to their author and to admins, so `alice`, `bob` and `charlie` each have
one waiting in **My Posts**. Bob's is the interesting case: it was published, gathered comments,
likes and views, and was then unpublished — unpublishing hides engagement rather than deleting it,
so that state is worth being able to see locally.

Published posts get staggered publication times an hour apart. The feed orders by `published_at`,
and identical timestamps would leave that `ORDER BY` without a tiebreaker, so a paged feed could
repeat or skip a post.

If the database already has data it will prompt before clearing it.

---

## Running Tests

```bash
./gradlew test                    # backend unit + integration tests in every module
(cd frontend && bash test.sh)     # frontend type-check, lint, and unit tests
./query-tests.sh                  # API E2E tests (starts its own server)
./e2e.sh                          # Playwright browser tests (starts its own servers)
```

Run these suites in order, audit the changes for refactoring, then repeat all four.
For Playwright alone with servers already running, use
`(cd frontend && npm run test:e2e)`.

Analytics tests in the root Kotlin test project exercise Java resolver classes;
`MixedLanguageAnalyticsIntegrationTest` verifies real Java/Kotlin GraphQL execution.
The Kotlin persistence adapter has its own H2 and SQLite integration tests. See
[the migration guide](JAVA_MODULE_MIGRATION_PLAN.md#testing-analysis-and-coverage)
for focused commands and Java coverage reports.

Current counts live in `TODO.md`, which is updated as part of finishing a phase.

---

## Kotlin and Java Static Analysis

Detekt 2.0.0-alpha.3 analyzes Kotlin production and test sources in the application,
checkedlist, AI, shared, and analytics-persistence projects. This version supports
Java 25 and Kotlin 2.3.21; Detekt 1.23.8's bundled compiler cannot run on Java 25.

It inherits its bundled defaults and applies the shared [detekt.yml](detekt.yml). It is part of Gradle's `check` task, so `./gradlew build` runs it automatically and fails on findings.

The configuration permits test/Ktor wildcard imports, long test lines, schema column widths, cohesive repository APIs, and guard clauses. Other default checks and thresholds remain active. A few method-level exceptions explain guard clauses and adapter error boundaries that the analyzer cannot distinguish. The original 229 findings and their rationale are recorded in [DETEKT_AUDIT.md](DETEKT_AUDIT.md); there is no baseline or ignored-failure setting.

```bash
./gradlew detekt                  # static analysis across all Kotlin projects
./gradlew :modules:analytics:lintJava  # Java compiler lint, with warnings treated as errors
./gradlew build                   # compile, test, and run static analysis
```

Reports are written to each project's `build/reports/detekt/` directory, including `detekt.html` and `detekt.sarif`.

The Java analytics tenant's `lintJava` task recompiles handwritten production
sources with `-Xlint:all -Werror -proc:none` against compiled generated types. It is
part of `check`; generated-source warnings do not mask application warnings.

## Markdown Files

### `README.md` — this file

Project overview, requirements, script reference, and links to other docs.

### `TODO.md` — feature phases and roadmap

Tracks every implementation phase with task checklists, technical approaches, and success criteria, along with the current test counts. Which phases are done and which is next is recorded there rather than repeated here.

### `CLAUDE.md` — AI assistant instructions

Instructions for Claude Code describing project conventions, coding standards, testing requirements, and architecture decisions. Not intended for human readers.

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────┐
│  Frontend (React 19 + TypeScript + Apollo Client)   │
│  Port 5173                                          │
└───────────────────────┬─────────────────────────────┘
                        │ HTTP
┌───────────────────────▼─────────────────────────────┐
│  Backend (Java/Kotlin + Viaduct + Ktor) Port 8080    │
│  /graphql  — GraphQL API                            │
│  /auth/*   — REST auth endpoints (register, login)  │
│  /health   — health check with DB connectivity      │
│  /metrics  — Prometheus metrics                     │
└───────────────────────┬─────────────────────────────┘
                        │ Exposed ORM
┌───────────────────────▼─────────────────────────────┐
│  SQLite (dev) / PostgreSQL (prod)                   │
└─────────────────────────────────────────────────────┘
```

The root application hosts the Kotlin core tenant and composes dependencies with
Koin. `:modules:checkedlist` is a Kotlin tenant; `:modules:analytics` is a pure Java
tenant whose four batched fields extend both post types. The ordinary Kotlin
`:modules:analytics-persistence` library implements analytics' Java repository
interface with Exposed. AI and shared helpers remain Kotlin libraries.

Java uses `viaduct.java.grts`, Kotlin uses `viaduct.api.grts`, and Viaduct carries
engine data between them. The root includes both 4.0 runtimes; the Java plugin
wires its annotation processor and registry. Existing schema signatures and stored
view data are preserved.

**Key decisions:**
- Single Ktor server on port 8080 — auth routes and GraphQL share one process, no CORS complexity
- Schema-first: root and tenant SDL under each project's `src/main/viaduct/schema` define the GraphQL contract; Viaduct generates resolver base classes
- Repository pattern — all database access is behind interfaces. Core repositories return immutable records with UUIDs; Exposed entities stay inside repositories and are materialized before the transaction closes.
- Checklist commands — `ChecklistService` owns input validation and author-only writes. `TransactionRunner` keeps authorization and multi-step changes atomic. Post deletion removes comments, likes, checklist items, and view counts, including when an admin deletes a user.
- Visibility — the shared `PostVisibility` policy applies to both post types and their item/comment/like nodes. Drafts are readable by their author and admins; checklist writes remain author-only.
- Checklist persistence — read resolvers depend on `ChecklistPostReader`; `ChecklistPostWriter` supplies writes. `ExposedChecklistPostRepository` implements their combined command contract in the root repository layer.
- Koin dependency injection — all resolvers use constructor injection. `KoinTenantCodeInjector` receives the application container explicitly, so resolver providers do not consult global Koin.
- JWT stored in `localStorage` as `authToken` + `authUser`
- Relay-style cursor pagination via `postsConnection(first, after)` with DB-level `LIMIT/OFFSET`
