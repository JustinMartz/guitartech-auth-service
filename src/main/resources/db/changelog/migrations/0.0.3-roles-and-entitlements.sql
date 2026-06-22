--liquibase formatted sql
--changeset guitartech:0.0.3-roles-and-entitlements

CREATE TABLE entitlement (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
);

CREATE TABLE role (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC')
);

CREATE TABLE role_entitlement (
    role_id BIGINT NOT NULL REFERENCES role(id) ON DELETE CASCADE,
    entitlement_id BIGINT NOT NULL REFERENCES entitlement(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, entitlement_id)
);

CREATE TABLE user_role (
    user_id BIGINT NOT NULL REFERENCES auth_user(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES role(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- ALTER TABLE auth_user DROP CONSTRAINT check_types;
-- ALTER TABLE auth_user DROP COLUMN role;
