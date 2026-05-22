ALTER TABLE reminders ADD COLUMN channels TEXT[] DEFAULT ARRAY['email', 'sms', 'push'];
