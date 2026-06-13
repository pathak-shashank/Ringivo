create table conversations (
    id uuid primary key,
    clinic_id uuid not null references clinics(id),
    patient_id uuid not null references patients(id),
    status varchar(30) not null check (status in ('OPEN', 'ASSIGNED', 'AI_HANDLED', 'CLOSED')),
    assigned_user_id uuid references user_accounts(id),
    unread_count integer not null default 0,
    last_message text,
    last_message_at timestamptz,
    ai_escalated boolean not null default false,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create table conversation_messages (
    id uuid primary key,
    conversation_id uuid not null references conversations(id),
    sender_type varchar(30) not null check (sender_type in ('PATIENT', 'USER', 'SYSTEM')),
    sender_id varchar(120),
    message text not null,
    message_type varchar(30) not null check (message_type in ('TEXT', 'SYSTEM')),
    ai_classification varchar(100),
    ai_confidence double precision,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create table conversation_assignments (
    id uuid primary key,
    conversation_id uuid not null references conversations(id),
    assigned_to uuid not null references user_accounts(id),
    assigned_at timestamptz not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create index idx_conversations_clinic_status on conversations(clinic_id, status);
create index idx_conversations_clinic_updated on conversations(clinic_id, updated_at);
create index idx_conversation_messages_conversation on conversation_messages(conversation_id, created_at);
