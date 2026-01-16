/*--------------------------------------------------------------------------------------------------------------------*/
/*  user_sessions */

DROP SEQUENCE IF EXISTS v1.user_sessions_seq CASCADE;
DROP TABLE IF EXISTS v1.user_sessions CASCADE;

CREATE SEQUENCE v1.user_sessions_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.user_sessions
(
    id                 BIGINT PRIMARY KEY DEFAULT nextval('v1.user_sessions_seq'::regclass),
    user_uuid          UUID         NOT NULL,
    refresh_token_hash VARCHAR(256) NOT NULL UNIQUE,
    expires_at         TIMESTAMPTZ  NOT NULL,
    created_at         TIMESTAMPTZ  NOT NULL,
    updated_at         TIMESTAMPTZ  NOT NULL,
    user_agent         VARCHAR(128) NOT NULL,
    ip_address         VARCHAR(64)  NOT NULL,
    device_type        VARCHAR(20)  NOT NULL,
    os                 VARCHAR(20)  NOT NULL,
    browser            VARCHAR(20),
    browser_version    VARCHAR(20),
    device_fingerprint VARCHAR(64)  NOT NULL,
    country_code       VARCHAR(2)   NOT NULL,
    city               VARCHAR(100) NOT NULL,
    login_method       VARCHAR(20)        DEFAULT 'email',
    session_type       VARCHAR(20)        DEFAULT 'web'
);

ALTER TABLE v1.user_sessions
    ADD CONSTRAINT user_sessions_to_user_fk FOREIGN KEY (user_uuid) REFERENCES v1.users (uuidId) ON DELETE CASCADE;

CREATE INDEX IF NOT EXISTS idx_user_sessions_user_id ON v1.user_sessions(user_id);
CREATE INDEX IF NOT EXISTS idx_user_sessions_refresh_token ON v1.user_sessions(refresh_token);
CREATE INDEX IF NOT EXISTS idx_user_sessions_token_expires ON v1.user_sessions(expires_at);
CREATE INDEX idx_user_sessions_expires_active ON v1.user_sessions (expires_at) WHERE expires_at < NOW();

/*--------------------------------------------------------------------------------------------------------------------*/