/*--------------------------------------------------------------------------------------------------------------------*/
/*  email_registry */

DROP SEQUENCE IF EXISTS v1.email_registry_seq CASCADE;
DROP TABLE IF EXISTS v1.email_registry CASCADE;

CREATE SEQUENCE v1.email_registry_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.email_registry
(
    id          BIGINT PRIMARY KEY   DEFAULT nextval('v1.email_registry_seq'::regclass),
    email_hash  VARCHAR(64) NOT NULL UNIQUE,
    holder_type INTEGER     NOT NULL, -- 1=USER, 2=RESERVED, 3=CHANGE_REQUEST
    holder_id   BIGINT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at  TIMESTAMPTZ           -- NULL для USER, NOW()+N min для RESERVED и CHANGE_REQUEST
);

CREATE INDEX email_registry_expires_idx ON v1.email_registry (expires_at) WHERE expires_at IS NOT NULL;

CREATE INDEX email_registry_holder_idx ON v1.email_registry (holder_type, holder_id);

/*--------------------------------------------------------------------------------------------------------------------*/