ALTER TABLE users ADD COLUMN verified BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE users ADD COLUMN otp_hash VARCHAR(100);
ALTER TABLE users ADD COLUMN otp_expires_at TIMESTAMPTZ;
ALTER TABLE users ADD COLUMN otp_attempts INT NOT NULL DEFAULT 0;
ALTER TABLE users ALTER COLUMN password_hash DROP NOT NULL; -- Google users have none
UPDATE users SET verified = TRUE; -- your existing test users