--liquibase formatted sql

--changeset guitartech:0.0.2-create-verification-table

CREATE TABLE email_verification_code (
    code VARCHAR(255) PRIMARY KEY,
    user_email VARCHAR(255) NOT NULL,
    is_invalid BOOLEAN NOT NULL DEFAULT FALSE,
    expires_on TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (now() + interval '10 minutes')
);