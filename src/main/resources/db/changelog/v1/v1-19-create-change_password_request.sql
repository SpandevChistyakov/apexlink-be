/*--------------------------------------------------------------------------------------------------------------------*/
/*  change_password_request */

DROP SEQUENCE IF EXISTS v1.change_password_request_seq CASCADE;
DROP TABLE IF EXISTS v1.change_password_request CASCADE;

CREATE SEQUENCE v1.change_password_request_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.change_password_request
(
    id           BIGINT PRIMARY KEY DEFAULT nextval('v1.change_password_request_seq'::regclass),
    user_uuid    UUID        NOT NULL,
    new_password VARCHAR(64),
    confirmed    TIMESTAMPTZ,
    canceled     TIMESTAMPTZ,
    created_at   TIMESTAMPTZ NOT NULL,
    completed    BOOLEAN     NOT NULL,
    success      BOOLEAN
);

ALTER TABLE v1.change_password_request
    ADD CONSTRAINT change_password_request_to_user_fk FOREIGN KEY (user_uuid) REFERENCES v1.users (uuid_id) ON DELETE CASCADE;

CREATE UNIQUE INDEX idx_change_password_request_active_user
    ON v1.change_password_request (user_uuid) WHERE NOT completed;

ALTER TABLE v1.change_password_request
    ADD CONSTRAINT change_password_request_success_required
        CHECK (
            (completed = FALSE AND success IS NULL) OR
            (completed = TRUE AND success IS NOT NULL)
            );

/*--------------------------------------------------------------------------------------------------------------------*/