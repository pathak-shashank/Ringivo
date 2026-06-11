# AGENTS: How to be productive in the Ringivo codebase

Purpose: Give a compact, actionable orientation for an AI coding agent that needs to explore, change, and run this project fast.

- Quick checklist for first actions
  - Read `README.md` for high-level context and local run commands
  - Open backend config: `backend/src/main/resources/application.yml`
  - Inspect security and public routes: `backend/src/main/java/com/ringivo/security/SecurityConfig.java`
  - Find external integrations: `backend/src/main/java/com/ringivo/integration/*`
  - Inspect frontend API client and token lifecycle: `frontend/src/api/client.js` and `frontend/src/api/tokenStore.js`

Big picture (one-paragraph)
- Ringivo is a two-tier app: a Spring Boot (Java 21, Spring Boot 3) backend that exposes a JSON REST API, and a React (Vite) frontend that uses that API. Data is persisted in PostgreSQL and schema is managed by Flyway. Local full-stack runs via `docker compose up --build` (see `docker-compose.yml`). The backend is opinionated about config binding (typed `@ConfigurationProperties` records), JWT-based auth, and feature toggles for external providers (WhatsApp, Exotel, Google Calendar, Email) that default to disabled and return simulated values for local runs.

Key directories & what to open first
- `backend/` — Spring Boot service. Open these files first:
  - `backend/pom.xml` (dependencies, MapStruct, Lombok)
  - `backend/src/main/resources/application.yml` (all runtime toggles and defaults)
  - `backend/src/main/java/com/ringivo/RingivoApplication.java` (app entry, scheduling and JPA auditing enabled)
  - `backend/src/main/java/com/ringivo/security/SecurityConfig.java` (JWT, CORS, permitted endpoints)
  - `backend/src/main/java/com/ringivo/controller/` (HTTP entry points; e.g. `WebhookController.java`)
  - `backend/src/main/java/com/ringivo/integration/` (external provider clients; Exotel, Whatsapp, Google Calendar)
  - `backend/src/main/resources/db/migration/` (Flyway migrations; e.g. `V1__init_schema.sql`)

- `frontend/` — React + Vite UI. Open:
  - `frontend/package.json` (scripts: `dev`, `build`, `preview`)
  - `frontend/src/api/client.js` (axios instance + token refresh flow)
  - `frontend/src/api/tokenStore.js` (localStorage keys and shape)
  - `frontend/src/context/AuthContext.jsx` (how the app bootstraps auth and profile)

How to run and debug (developer workflows)
- Full stack (recommended for quick end-to-end):
  - From project root: `docker compose up --build` (backend→:8080, frontend→:3000, postgres→:5432)
- Backend only (fast iteration):
  - Ensure Postgres is running and env matches `.env.example`
  - `cd backend && mvn spring-boot:run` or `mvn -f backend/pom.xml spring-boot:run`
  - Or build artifact: `mvn -f backend/pom.xml clean package` then `java -jar backend/target/ringivo-backend-0.1.0.jar`
- Frontend only:
  - `cd frontend && npm install && npm run dev` (set `VITE_API_BASE_URL` if backend is not at the default)
- Docker: backend and frontend Dockerfiles are at `backend/Dockerfile` and `frontend/Dockerfile`; `docker-compose.yml` composes them and Postgres.

Important runtime conventions (project-specific)
- Config binding: runtime options are exposed in `application.yml` under `ringivo.*` and mapped into typed `@ConfigurationProperties` records (see `backend/src/main/java/com/ringivo/config/*`). Look for `record` classes rather than only POJOs.
- Feature toggles for external providers: every provider has an `enabled` flag in `application.yml` (example: `ringivo.whatsapp.enabled`). When disabled, provider implementations return simulated IDs/statuses — see `ExotelProvider#createCall` and `GoogleCalendarClient#createEvent` for examples.
- Security: JWT auth is central. Public endpoints include `/api/auth/**` and `/api/webhooks/**` (see `SecurityConfig`). Frontend expects access/refresh tokens stored in localStorage under keys `ringivo.accessToken` and `ringivo.refreshToken` and will POST to `/api/auth/refresh` when a 401 occurs (`frontend/src/api/client.js`).
- Data model & mapping: domain entities live under `entity/`, DTOs under `dto/`, and MapStruct mappers under `mapper/`. The project uses MapStruct annotation processors configured in `pom.xml`.
- Auditing & scheduling: JPA auditing is enabled (`@EnableJpaAuditing`), and scheduled jobs (reminders, review requests) are enabled (`@EnableScheduling`) — find cron defaults in `application.yml` under `ringivo.scheduler`.

Integration points and webhooks
- Webhook endpoints (public):
  - `POST /api/webhooks/missed-call` → `WebhookController::missedCall` → `MissedCallService`
  - `POST /api/webhooks/ivr` → `WebhookController::ivr` → `IvrService`
- External provider clients:
  - Exotel: `backend/src/main/java/com/ringivo/integration/ExotelProvider.java`
  - WhatsApp/Meta: `backend/src/main/java/com/ringivo/integration/MetaCloudWhatsappProvider.java` and `WhatsappProvider.java`
  - Google Calendar: `backend/src/main/java/com/ringivo/integration/GoogleCalendarClient.java`
- Database migrations: Flyway scripts in `backend/src/main/resources/db/migration/` run automatically on startup if `spring.flyway.enabled` (default true).

Agent search & edit heuristics (how to find things quickly)
- To find endpoints: search `@RestController` and `@RequestMapping` (backend controller package). Use `grep` for `@RequestMapping("/api` or `@PostMapping`.
- To find external calls: search `integration` package and classes implementing `TelephonyProvider` / `WhatsappProvider`.
- To find configuration values: search `@ConfigurationProperties` or open `application.yml` and map to classes in `backend/src/main/java/com/ringivo/config`.
- To understand auth flow: inspect `SecurityConfig`, `JwtAuthenticationFilter`, and frontend `api/client.js` interceptor lines that implement refresh.

Files an agent will commonly modify and why
- `backend/src/main/java/com/ringivo/controller/*` — change API surface
- `backend/src/main/java/com/ringivo/service/*` — business logic and side effects
- `backend/src/main/java/com/ringivo/integration/*` — provider behavior (mock vs real)
- `backend/src/main/resources/application.yml` / `.env.example` — toggles, credentials, CORS
- `frontend/src/api/*` — client behavior and token handling

Credentials & seeded accounts (for local testing)
- See `README.md` for seeded users (admin / super) and `.env.example` for defaults. Do not commit production secrets.

Minimal safety notes for agents
- Never commit real secrets. Use `.env` or CI secrets for production values and keep `JWT_SECRET` out of VCS.
- Tests are not comprehensive; run the backend locally and exercise webhook endpoints with sample payloads.

If you need more context, open these files in order:
- `README.md`
- `backend/pom.xml`
- `backend/src/main/resources/application.yml`
- `backend/src/main/java/com/ringivo/security/SecurityConfig.java`
- `backend/src/main/java/com/ringivo/controller/WebhookController.java`
- `backend/src/main/java/com/ringivo/integration/ExotelProvider.java`
- `frontend/src/api/client.js`

---
Generated by an automated agent: this file aims to contain only discoverable, actionable patterns from the repository (no aspirational or generic guidance).
