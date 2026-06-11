# API Documentation

Swagger is available at `/swagger-ui.html` when the backend is running.

## Auth

| Method | Path | Description |
| --- | --- | --- |
| POST | `/api/auth/login` | Login and receive access/refresh tokens |
| POST | `/api/auth/refresh` | Rotate refresh token and receive a new access token |
| POST | `/api/auth/logout` | Revoke refresh token |
| GET | `/api/profile` | Current user profile |

## Dashboard

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/dashboard` | Clinic metrics and upcoming appointments |

## Appointments

| Method | Path | Description |
| --- | --- | --- |
| POST | `/api/appointments` | Create appointment |
| GET | `/api/appointments?date=&patient=&status=&page=&size=&sort=` | Search appointments |
| GET | `/api/appointments/{id}` | Appointment details |
| PUT | `/api/appointments/{id}` | Update appointment |
| PATCH | `/api/appointments/{id}/reschedule` | Reschedule appointment |
| PATCH | `/api/appointments/{id}/cancel` | Cancel appointment |

## Patients

| Method | Path | Description |
| --- | --- | --- |
| POST | `/api/patients` | Create patient |
| GET | `/api/patients?query=&page=&size=&sort=` | Search patients |
| GET | `/api/patients/{id}` | Patient details |
| PUT | `/api/patients/{id}` | Update patient |
| DELETE | `/api/patients/{id}` | Delete patient |

## Missed Calls

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/missed-calls` | List missed calls |
| GET | `/api/missed-calls/{id}/events` | List missed call workflow events |
| PATCH | `/api/missed-calls/{id}/recover` | Mark call recovered |

## IVR

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/ivr-logs` | List IVR selection logs |

## Settings

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/settings/clinic` | Current clinic profile |
| GET | `/api/settings` | Current clinic booking settings |
| PUT | `/api/settings` | Update booking settings |

## Clinics

Requires `SUPER_ADMIN`.

| Method | Path | Description |
| --- | --- | --- |
| POST | `/api/clinics` | Create clinic |
| GET | `/api/clinics` | List clinics |
| GET | `/api/clinics/{id}` | Clinic details |
| PUT | `/api/clinics/{id}` | Update clinic |
| DELETE | `/api/clinics/{id}` | Deactivate clinic |

## Webhooks

| Method | Path | Description |
| --- | --- | --- |
| POST | `/api/webhooks/missed-call` | Record missed call and trigger WhatsApp recovery |
| POST | `/api/webhooks/ivr` | Record IVR selection |

## Support

| Method | Path | Description |
| --- | --- | --- |
| POST | `/api/support` | Submit support request |
