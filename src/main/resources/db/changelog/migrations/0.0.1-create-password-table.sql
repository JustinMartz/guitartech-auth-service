--liquibase formatted sql
--changeset guitartech:0.0.1-create-user-table

CREATE TABLE password (
    id BIGSERIAL PRIMARY KEY NOT NULL UNIQUE,
    user_id BIGSERIAL NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    updated_on TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') NOT NULL
);