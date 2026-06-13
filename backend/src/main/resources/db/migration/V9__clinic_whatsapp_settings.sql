create table clinic_whatsapp_settings (
    id uuid primary key,
    clinic_id uuid not null unique references clinics(id),
    phone_number varchar(30) not null,
    phone_number_id varchar(120),
    business_account_id varchar(120),
    access_token text,
    status varchar(30) not null check (status in ('NOT_CONNECTED', 'PENDING', 'CONNECTED', 'FAILED')),
    enabled boolean not null default false,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create unique index idx_clinic_whatsapp_settings_phone_number_id
    on clinic_whatsapp_settings(phone_number_id)
    where phone_number_id is not null;

create index idx_clinic_whatsapp_settings_phone_number
    on clinic_whatsapp_settings(phone_number);

create index idx_clinic_whatsapp_settings_enabled
    on clinic_whatsapp_settings(enabled, status);
