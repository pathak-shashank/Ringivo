create table doctor_away_times (
    id uuid primary key,
    clinic_id uuid not null references clinics(id),
    start_at timestamptz not null,
    end_at timestamptz not null,
    reason varchar(255),
    created_at timestamptz not null,
    updated_at timestamptz not null,
    created_by varchar(120) not null,
    updated_by varchar(120) not null
);

create index idx_doctor_away_time_clinic_id on doctor_away_times(clinic_id);
create index idx_doctor_away_time_start_end on doctor_away_times(start_at, end_at);
