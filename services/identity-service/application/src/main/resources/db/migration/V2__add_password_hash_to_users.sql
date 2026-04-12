-- Store hashed passwords (BCrypt) for authentication.
ALTER TABLE users
ADD COLUMN password_hash VARCHAR(255) NOT NULL;

