/*--------------------------------------------------------------------------------------------------------------------*/
/*  change_email_request */

DROP SEQUENCE IF EXISTS v1.change_email_request_seq CASCADE;
DROP TABLE IF EXISTS v1.change_email_request CASCADE;

CREATE SEQUENCE v1.change_email_request_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.change_email_request
(
    id                      BIGINT PRIMARY KEY                DEFAULT nextval('v1.change_email_request_seq'::regclass),
    user_uuid               UUID                     NOT NULL,
    new_email_encrypted     BYTEA                    NOT NULL,
    new_email_iv            BYTEA                    NOT NULL,
    new_email_hash          VARCHAR(64)              NOT NULL,
    old_email_encrypted     BYTEA                    NOT NULL,
    old_email_iv            BYTEA                    NOT NULL,
    old_email_hash          VARCHAR(64)              NOT NULL,
    confirm_code            INTEGER                  NOT NULL,
    code_confirmed          TIMESTAMP WITH TIME ZONE,
    confirmed_from_old_mail TIMESTAMP WITH TIME ZONE,
    canceled_from_old_mail  TIMESTAMP WITH TIME ZONE,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    user_agent              VARCHAR(128)             NOT NULL,
    ip_address              VARCHAR(64)              NOT NULL,
    attempts_cnt            INTEGER                  NOT NULL DEFAULT 0,
    completed               BOOLEAN                  NOT NULL,
    success                 BOOLEAN
);

ALTER TABLE v1.change_email_request
    ADD CONSTRAINT change_email_request_to_user_fk FOREIGN KEY (user_uuid) REFERENCES v1.users (uuid_id) ON DELETE CASCADE;

CREATE UNIQUE INDEX idx_change_email_request_active_user
    ON v1.change_email_request (user_uuid) WHERE NOT completed;

ALTER TABLE v1.change_email_request
    ADD CONSTRAINT success_required CHECK (completed = FALSE OR success IS NOT NULL);

/*--------------------------------------------------------------------------------------------------------------------*/