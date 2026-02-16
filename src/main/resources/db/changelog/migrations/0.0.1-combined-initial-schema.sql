--liquibase formatted sql

--changeset guitartech:0.0.1-combined-initial-schema


CREATE TABLE auth_user (
    id BIGSERIAL PRIMARY KEY,
    external_id UUID NOT NULL UNIQUE,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255),
    role VARCHAR(255) NOT NULL DEFAULT 'PLAYER',
    is_paid_user BOOLEAN NOT NULL DEFAULT FALSE,
    created_on TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_on TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    deleted_on TIMESTAMP WITH TIME ZONE
);

ALTER TABLE auth_user
    ADD CONSTRAINT check_types 
    CHECK (role = 'PLAYER' OR role = 'ADMIN');

CREATE INDEX idx_auth_user_username ON auth_user(username);
CREATE INDEX idx_auth_user_email ON auth_user(email);
CREATE INDEX idx_auth_user_external_id ON auth_user(external_id);

CREATE TABLE password (
    id BIGSERIAL PRIMARY KEY NOT NULL UNIQUE,
    user_id BIGSERIAL NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    updated_on TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') NOT NULL
);


