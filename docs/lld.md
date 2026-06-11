# Ringivo LLD

## Backend Packages

- `config`: YAML-backed configuration, OpenAPI, audit, sample data
- `security`: JWT, authentication filter, principal, Spring Security setup
- `controller`: REST endpoints
- `service`: business use cases and tenant checks
- `repository`: Spring Data JPA repositories
- `entity`: JPA entities and enums
- `dto`: request/response contracts
- `mapper`: MapStruct mappers
- `exception`: global error handling
- `integration`: WhatsApp, Exotel, Google Calendar adapters
- `scheduler`: reminder and review jobs
- `util`: tenant context and hashing

## Core Rules

- Every tenant-owned table has `clinic_id`.
- Services fetch records by `id` and `clinic_id`.
- Appointments validate clinic working hours, daily limits, and concurrent slot limits.
- Appointment booking creates a Google Calendar event and stores `googleEventId`.
- Appointment cancellation deletes the Google Calendar event.
- Missed-call webhooks create a missed-call record, store events, and send WhatsApp buttons.
- IVR webhooks store caller selections and map digits to routing actions.

## Frontend Structure

- `api`: Axios services and token handling
- `context`: authentication state
- `hooks`: React Query data hooks
- `components/layout`: protected routes and shell navigation
- `pages`: feature pages
- `utils`: formatting helpers

## Error Handling

The backend returns a consistent `ApiError` with timestamp, status, message, path, and validation field errors. The frontend shows API failures through inline states and toast notifications.
