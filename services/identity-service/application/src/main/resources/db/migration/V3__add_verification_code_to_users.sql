-- Add verification_code column to users table for email verification flow.
ALTER TABLE users
ADD COLUMN verification_code VARCHAR(36);
