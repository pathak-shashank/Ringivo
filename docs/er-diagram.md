# ER Diagram

```mermaid
erDiagram
  CLINICS ||--|| CLINIC_SETTINGS : has
  CLINICS ||--o{ USER_ACCOUNTS : owns
  CLINICS ||--o{ PATIENTS : owns
  CLINICS ||--o{ APPOINTMENTS : owns
  PATIENTS ||--o{ APPOINTMENTS : books
  CLINICS ||--o{ MISSED_CALLS : receives
  MISSED_CALLS ||--o{ MISSED_CALL_EVENTS : records
  CLINICS ||--o{ IVR_LOGS : records
  USER_ACCOUNTS ||--o{ REFRESH_TOKENS : issues

  CLINICS {
    uuid id PK
    string name
    string phone
    string whatsapp_number
    string email
    string address
    string timezone
    boolean active
  }

  CLINIC_SETTINGS {
    uuid id PK
    uuid clinic_id FK
    string working_hours_start
    string working_hours_end
    int slot_duration_minutes
    int daily_appointment_limit
    int concurrent_appointment_limit
    string google_review_link
  }

  USER_ACCOUNTS {
    uuid id PK
    uuid clinic_id FK
    string name
    string email
    string password_hash
    string role
    boolean active
  }

  PATIENTS {
    uuid id PK
    uuid clinic_id FK
    string name
    string mobile
    string email
    string notes
  }

  APPOINTMENTS {
    uuid id PK
    uuid clinic_id FK
    uuid patient_id FK
    timestamptz start_at
    timestamptz end_at
    string status
    string reason
    string notes
    string google_event_id
  }

  MISSED_CALLS {
    uuid id PK
    uuid clinic_id FK
    string patient_mobile
    string patient_name
    string call_sid
    timestamptz received_at
    string status
    boolean recovered
  }

  MISSED_CALL_EVENTS {
    uuid id PK
    uuid missed_call_id FK
    string event_type
    timestamptz event_at
    text payload
  }

  IVR_LOGS {
    uuid id PK
    uuid clinic_id FK
    string caller_number
    string call_sid
    string selection
    string action
    timestamptz selected_at
  }

  REFRESH_TOKENS {
    uuid id PK
    uuid user_id FK
    string token_hash
    timestamptz expires_at
    boolean revoked
  }
```
