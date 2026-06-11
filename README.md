# Ringivo

Ringivo is a production-ready MVP SaaS for clinic automation: missed call recovery, WhatsApp appointment booking, IVR routing, Google Calendar synchronization, clinic dashboards, appointment and patient management, tenant-scoped settings, and JWT-secured multi-tenant access.

## Stack

- Backend: Java 21, Spring Boot 3, Maven, Spring Security, Spring Data JPA, Hibernate, Flyway, PostgreSQL, OpenAPI, Lombok, MapStruct
- Frontend: React 19, React Router, Axios, Material UI, React Query, React Hook Form
- Infrastructure: Docker, Docker Compose

## Project Structure

```text
backend/                 Spring Boot API
frontend/                React dashboard
docs/                    HLD, LLD, API, ER, sequence diagrams
docker-compose.yml       Local full-stack runtime
.env.example             Environment reference
```

## Local Run With Docker

```bash
docker compose up --build
```

- Frontend: http://localhost:3000
- Backend: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- PostgreSQL: localhost:5432

Seeded users:

- Clinic admin: `admin@ringivo.local` / `Ringivo@12345`
- Super admin: `super@ringivo.local` / `Ringivo@12345`

## Local Run Without Docker

Start PostgreSQL and create a database/user matching `.env.example`, then:

```bash
cd backend
mvn spring-boot:run
```

```bash
cd frontend
npm install
npm run dev
```

The frontend expects `VITE_API_BASE_URL=http://localhost:8080`.

## Configuration

Runtime configuration is defined in `backend/src/main/resources/application.yml` and bound with `@ConfigurationProperties` classes for WhatsApp, Exotel, Google Calendar, JWT, database, email, default clinic settings, messages, and sample data.

External providers are disabled by default. When disabled, provider implementations return simulated IDs so local workflows remain functional.

## Deployment

1. Build immutable backend and frontend images.
2. Provision PostgreSQL 16+ with automated backups.
3. Set all secrets through environment variables, especially `JWT_SECRET`, database credentials, provider credentials, and CORS origins.
4. Run Flyway migrations on startup or as a release job.
5. Place the backend behind TLS and restrict `/actuator` exposure to health endpoints.
6. Serve the frontend from a CDN or Nginx and set `VITE_API_BASE_URL` at build time.
7. Configure provider webhooks:
   - Missed calls: `POST /api/webhooks/missed-call`
   - IVR: `POST /api/webhooks/ivr`

## Documentation

- [High-Level Design](docs/hld.md)
- [Low-Level Design](docs/lld.md)
- [Sequence Diagrams](docs/sequence-diagrams.md)
- [ER Diagram](docs/er-diagram.md)
- [API Documentation](docs/api.md)
