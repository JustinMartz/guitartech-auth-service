--liquibase formatted sql
--changeset guitartech:0.0.4-fix-updated-on-column

ALTER TABLE auth_user ALTER COLUMN updated_on DROP DEFAULT;
