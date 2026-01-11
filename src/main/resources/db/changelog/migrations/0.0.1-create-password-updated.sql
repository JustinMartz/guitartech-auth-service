--liquibase formatted sql
--changeset guitartech:0.0.1-create-password-updated.sql

ALTER TABLE auth_user ADD COLUMN password_updated_on TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC');
ALTER TABLE auth_user
  ALTER COLUMN created_on SET DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
  ALTER COLUMN updated_on SET DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC');