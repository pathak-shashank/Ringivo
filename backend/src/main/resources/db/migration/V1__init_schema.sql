create table clinics (
    id uuid primary key,
    name varchar(160) not null,
    phone varchar(30) not null,
    whatsapp_number varchar(30) not null,
    email varchar(180) not null,
    address varchar(500) not null,
    timezone varchar(80) not null,
    active boolean not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create table clinic_settings (
    id uuid primary key,
    clinic_id uuid not null unique references clinics(id),
    working_hours_start varchar(5) not null,
    working_hours_end varchar(5) not null,
    slot_duration_minutes integer not null check (slot_duration_minutes between 5 and 240),
    daily_appointment_limit integer not null check (daily_appointment_limit > 0),
    concurrent_appointment_limit integer not null check (concurrent_appointment_limit > 0),
    google_review_link varchar(600) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create table user_accounts (
    id uuid primary key,
    clinic_id uuid references clinics(id),
    name varchar(140) not null,
    email varchar(180) not null unique,
    password_hash varchar(255) not null,
    role varchar(40) not null check (role in ('SUPER_ADMIN', 'CLINIC_ADMIN', 'RECEPTIONIST')),
    active boolean not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create table patients (
    id uuid primary key,
    clinic_id uuid not null references clinics(id),
    name varchar(140) not null,
    mobile varchar(30) not null,
    email varchar(180),
    notes varchar(2000),
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null,
    unique (clinic_id, mobile)
);

create table appointments (
    id uuid primary key,
    clinic_id uuid not null references clinics(id),
    patient_id uuid not null references patients(id),
    start_at timestamptz not null,
    end_at timestamptz not null,
    status varchar(30) not null check (status in ('BOOKED', 'CONFIRMED', 'CANCELLED', 'COMPLETED', 'NO_SHOW')),
    reason varchar(300),
    notes varchar(2000),
    google_event_id varchar(200),
    reminder_sent boolean not null,
    review_requested boolean not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create table missed_calls (
    id uuid primary key,
    clinic_id uuid not null references clinics(id),
    patient_mobile varchar(30) not null,
    patient_name varchar(140),
    call_sid varchar(120) not null,
    received_at timestamptz not null,
    status varchar(40) not null check (status in ('NEW', 'WHATSAPP_SENT', 'BOOKING_PENDING', 'RECOVERED', 'CLOSED')),
    recovered boolean not null,
    whatsapp_triggered_at timestamptz,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create table missed_call_events (
    id uuid primary key,
    missed_call_id uuid not null references missed_calls(id),
    event_type varchar(80) not null,
    event_at timestamptz not null,
    payload text not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create table ivr_logs (
    id uuid primary key,
    clinic_id uuid not null references clinics(id),
    caller_number varchar(30) not null,
    call_sid varchar(120) not null,
    selection varchar(10) not null,
    action varchar(60) not null check (action in ('BOOK_APPOINTMENT', 'EMERGENCY', 'TALK_TO_RECEPTIONIST', 'UNKNOWN')),
    selected_at timestamptz not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create table refresh_tokens (
    id uuid primary key,
    user_id uuid not null references user_accounts(id),
    token_hash varchar(128) not null unique,
    expires_at timestamptz not null,
    revoked boolean not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create unique index idx_user_accounts_email on user_accounts(email);
create unique index idx_patients_clinic_mobile on patients(clinic_id, mobile);
create index idx_patients_clinic_name on patients(clinic_id, name);
create index idx_appointments_clinic_start on appointments(clinic_id, start_at);
create index idx_appointments_clinic_status on appointments(clinic_id, status);
create index idx_missed_calls_clinic_received on missed_calls(clinic_id, received_at);
create index idx_missed_calls_status on missed_calls(clinic_id, status);
create index idx_ivr_logs_clinic_selected on ivr_logs(clinic_id, selected_at);
create unique index idx_refresh_tokens_hash on refresh_tokens(token_hash);
