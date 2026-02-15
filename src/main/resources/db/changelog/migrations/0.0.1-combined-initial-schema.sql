--liquibase formatted sql

--changeset guitartech:0.0.1-combined-initial-schema
CREATE TABLE auth_user (
    id BIGSERIAL PRIMARY KEY,
    external_id UUID NOT NULL UNIQUE,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255),
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL DEFAULT 'PLAYER',
    is_paid_user BOOLEAN NOT NULL DEFAULT FALSE,
    created_on TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    updated_on TIMESTAMP WITH TIME ZONE,
    password_updated_on TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC'),
    deleted_on TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_auth_user_username ON auth_user(username);
CREATE INDEX idx_auth_user_email ON auth_user(email);
CREATE INDEX idx_auth_user_external_id ON auth_user(external_id);

CREATE TABLE password (
    id BIGSERIAL PRIMARY KEY NOT NULL UNIQUE,
    user_id BIGSERIAL NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    updated_on TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC') NOT NULL
);

CREATE OR REPLACE FUNCTION update_auth_user_updated_on()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_on = CURRENT_TIMESTAMP AT TIME ZONE 'UTC';
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER auth_user_updated_on_trigger
BEFORE UPDATE ON auth_user
FOR EACH ROW
EXECUTE FUNCTION update_auth_user_updated_on();
