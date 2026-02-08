--liquibase formatted sql
--changeset guitartech:0.0.5-add-updated-on-function splitStatements:false

CREATE OR REPLACE FUNCTION update_auth_user_updated_on()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_on = CURRENT_TIMESTAMP AT TIME ZONE 'UTC';
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

--changeset guitartech:0.0.5-add-updated-on-trigger

CREATE TRIGGER auth_user_updated_on_trigger
BEFORE UPDATE ON auth_user
FOR EACH ROW
EXECUTE FUNCTION update_auth_user_updated_on();
