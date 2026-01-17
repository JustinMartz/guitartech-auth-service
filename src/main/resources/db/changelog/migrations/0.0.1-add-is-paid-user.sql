--liquibase formatted sql
--changeset guitartech:0.0.1-add-is-paid-user.sql

ALTER TABLE auth_user ADD COLUMN is_paid_user BOOLEAN NOT NULL DEFAULT FALSE;
