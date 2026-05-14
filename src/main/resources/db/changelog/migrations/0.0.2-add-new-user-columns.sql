--liquibase formatted sql

--changeset guitartech:0.0.2-add-new-user-columns.sql

ALTER TABLE auth_user
    ADD COLUMN is_registered BOOLEAN DEFAULT FALSE NOT NULL,
    ADD COLUMN registration_locked_on TIMESTAMP WITH TIME ZONE;