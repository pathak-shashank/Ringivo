ALTER TABLE subscriptions ADD COLUMN created_by VARCHAR(120);
ALTER TABLE subscriptions ADD COLUMN updated_by VARCHAR(120);

-- Update existing rows if any (unlikely since it failed at startup)
UPDATE subscriptions SET created_by = 'system' WHERE created_by IS NULL;
UPDATE subscriptions SET updated_by = 'system' WHERE updated_by IS NULL;

ALTER TABLE subscriptions ALTER COLUMN created_by SET NOT NULL;
ALTER TABLE subscriptions ALTER COLUMN updated_by SET NOT NULL;
