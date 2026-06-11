-- Add subscription and trial tracking to clinics table

alter table clinics add column subscription_plan varchar(30) not null default 'TRIAL';
alter table clinics add column status varchar(30) not null default 'ACTIVE';
alter table clinics add column trial_start_date date;
alter table clinics add column trial_end_date date;
alter table clinics add column subscription_start_date date;
alter table clinics add column subscription_end_date date;

-- Add constraints
alter table clinics add constraint check_subscription_plan check (subscription_plan in ('TRIAL', 'STARTER', 'PROFESSIONAL', 'ENTERPRISE'));
alter table clinics add constraint check_status check (status in ('ACTIVE', 'SUSPENDED', 'EXPIRED_TRIAL', 'INACTIVE'));
alter table clinics add constraint check_trial_dates check (trial_start_date is null or trial_end_date is null or trial_start_date <= trial_end_date);
alter table clinics add constraint check_subscription_dates check (subscription_start_date is null or subscription_end_date is null or subscription_start_date <= subscription_end_date);

-- Create indexes for filtering
create index idx_clinics_status on clinics(status);
create index idx_clinics_subscription_plan on clinics(subscription_plan);
create index idx_clinics_trial_end_date on clinics(trial_end_date) where subscription_plan = 'TRIAL';

