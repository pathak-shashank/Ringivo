# Sequence Diagrams

## Login

```mermaid
sequenceDiagram
  actor User
  participant UI as React App
  participant API as Auth API
  participant DB as PostgreSQL
  User->>UI: Submit email and password
  UI->>API: POST /api/auth/login
  API->>DB: Load user by email
  API->>API: Verify password and create JWT
  API->>DB: Store refresh token hash
  API-->>UI: Access token, refresh token, profile
```

## Missed Call Recovery

```mermaid
sequenceDiagram
  participant Exotel
  participant API as Ringivo API
  participant DB as PostgreSQL
  participant WA as WhatsApp
  Exotel->>API: POST /api/webhooks/missed-call
  API->>DB: Create missed call
  API->>DB: Store MISSED_CALL_RECEIVED event
  API->>WA: Send interactive buttons
  API->>DB: Mark WHATSAPP_SENT and store event
  API-->>Exotel: Missed call response
```

## Appointment Booking

```mermaid
sequenceDiagram
  actor Staff
  participant UI as React App
  participant API as Appointment API
  participant DB as PostgreSQL
  participant GCal as Google Calendar
  Staff->>UI: Create appointment
  UI->>API: POST /api/appointments
  API->>DB: Load tenant settings and patient
  API->>API: Validate hours and limits
  API->>DB: Save appointment
  API->>GCal: Create calendar event
  API->>DB: Store Google event ID
  API-->>UI: Appointment response
```

## IVR Routing

```mermaid
sequenceDiagram
  participant Exotel
  participant API as Ringivo API
  participant DB as PostgreSQL
  Exotel->>API: POST /api/webhooks/ivr
  API->>API: Map digit to action
  API->>DB: Store IVR log
  API-->>Exotel: IVR log response
```
