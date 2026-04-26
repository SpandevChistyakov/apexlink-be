/*--------------------------------------------------------------------------------------------------------------------*/
/*  reserved_users */

DROP SEQUENCE IF EXISTS v1.reserved_users_seq CASCADE;
DROP TABLE IF EXISTS v1.reserved_users CASCADE;

CREATE SEQUENCE v1.reserved_users_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.reserved_users
(
    id              BIGINT PRIMARY KEY DEFAULT nextval('v1.reserved_users_seq'::regclass),
    uuid_id         UUID         NOT NULL UNIQUE,
    gender          INTEGER      NOT NULL,
    name            VARCHAR(64)  NOT NULL,
    birth_date      DATE         NOT NULL,
    pass            VARCHAR(256) NOT NULL,
    goal            INTEGER      NOT NULL,
    city_id         BIGINT       NOT NULL,
    email_encrypted BYTEA        NOT NULL,
    email_iv        BYTEA        NOT NULL,
    email_hash      VARCHAR(64)  NOT NULL UNIQUE,
    time_mark       BIGINT       NOT NULL,
    confirm_token   VARCHAR(6)   NOT NULL
);

/*--------------------------------------------------------------------------------------------------------------------*/