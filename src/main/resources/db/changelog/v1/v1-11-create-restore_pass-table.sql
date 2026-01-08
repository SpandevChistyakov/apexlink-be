/*--------------------------------------------------------------------------------------------------------------------*/
/*  restore_pass */

DROP SEQUENCE IF EXISTS v1.RESTORE_PASS_SEQ CASCADE;
DROP TABLE IF EXISTS v1.restore_pass CASCADE;

CREATE SEQUENCE v1.RESTORE_PASS_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.restore_pass
(
    id              BIGINT PRIMARY KEY DEFAULT nextval('v1.RESTORE_PASS_SEQ'::regclass),
    email_encrypted BYTEA                    NOT NULL,
    email_iv        BYTEA                    NOT NULL,
    email_hash      VARCHAR(64)              NOT NULL UNIQUE,
    confirm_token   VARCHAR(128)             NOT NULL,
    expires_at      TIMESTAMP WITH TIME ZONE NOT NULL
);

/*--------------------------------------------------------------------------------------------------------------------*/