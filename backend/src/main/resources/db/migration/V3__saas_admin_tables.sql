CREATE TABLE subscriptions (
    id UUID PRIMARY KEY,
    clinic_id UUID NOT NULL REFERENCES clinics(id),
    plan VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    start_date DATE,
    end_date DATE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE subscription_history (
    id UUID PRIMARY KEY,
    clinic_id UUID NOT NULL REFERENCES clinics(id),
    old_plan VARCHAR(30),
    new_plan VARCHAR(30),
    changed_by VARCHAR(120),
    changed_at TIMESTAMPTZ NOT NULL,
    remarks VARCHAR(500)
);

ALTER TABLE clinics ADD COLUMN owner_name VARCHAR(140);
ALTER TABLE clinics ADD COLUMN specialization VARCHAR(100);
ALTER TABLE clinics ADD COLUMN number_of_doctors INTEGER;

CREATE INDEX idx_subscriptions_clinic_id ON subscriptions(clinic_id);
CREATE INDEX idx_subscription_history_clinic_id ON subscription_history(clinic_id);
