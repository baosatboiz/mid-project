-- Remove legacy columns that are no longer part of the identity contract.
ALTER TABLE users
DROP COLUMN IF EXISTS first_name,
DROP COLUMN IF EXISTS last_name,
DROP COLUMN IF EXISTS verification_code;
