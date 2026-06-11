# Ringivo HLD

## Overview

Ringivo is a multi-tenant clinic automation SaaS. Each clinic owns patients, appointments, missed calls, IVR logs, and settings. Users authenticate with JWT and operate inside their clinic tenant unless they are `SUPER_ADMIN`.

## Components

```mermaid
flowchart LR
  User[Clinic Staff] --> Web[React App]
  Web --> API[Spring Boot API]
  API --> DB[(PostgreSQL)]
  API --> WA[WhatsApp Provider]
  API --> Tel[Exotel Provider]
  API --> GCal[Google Calendar]
  Tel --> API
  Scheduler[Spring Schedulers] --> API
```

## Tenancy

Tenant ownership is enforced with `clinic_id` foreign keys and service-level access through `TenantService`. Clinic users operate on their authenticated clinic. `SUPER_ADMIN` can administer clinic records through `/api/clinics`.

## Security

- Stateless JWT access tokens
- Rotating refresh tokens stored as SHA-256 hashes
- Roles: `SUPER_ADMIN`, `CLINIC_ADMIN`, `RECEPTIONIST`
- Public endpoints are limited to authentication, health, Swagger, and provider webhooks

## Integration Strategy

External systems are behind interfaces:

- `WhatsappProvider` -> `MetaCloudWhatsappProvider`
- `TelephonyProvider` -> `ExotelProvider`
- `GoogleCalendarClient`

Provider credentials, endpoints, templates, and enable flags come from `application.yml`.
