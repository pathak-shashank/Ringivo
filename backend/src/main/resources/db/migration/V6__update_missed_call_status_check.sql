ALTER TABLE missed_calls DROP CONSTRAINT IF EXISTS missed_calls_status_check;
ALTER TABLE missed_calls ADD CONSTRAINT missed_calls_status_check CHECK (status IN ('NEW', 'WHATSAPP_SENT', 'BOOKING_PENDING', 'CALLBACK_REQUESTED', 'RECOVERED', 'CLOSED'));
