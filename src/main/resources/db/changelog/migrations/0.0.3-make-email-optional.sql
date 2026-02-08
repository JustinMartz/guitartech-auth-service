--liquibase formatted sql
--changeset guitartech:0.0.3-make-email-optional

ALTER TABLE auth_user ALTER COLUMN email DROP NOT NULL;
