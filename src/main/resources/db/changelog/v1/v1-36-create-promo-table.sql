DROP TABLE IF EXISTS v1.promo CASCADE;
DROP SEQUENCE IF EXISTS v1.promo_seq CASCADE;

CREATE SEQUENCE v1.promo_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.promo (
                          id              BIGINT PRIMARY KEY DEFAULT nextval('v1.promo_seq'::regclass),
                          city_id         BIGINT NOT NULL REFERENCES v1.cities (id),
                          email_encrypted BYTEA NOT NULL,
                          email_iv        BYTEA NOT NULL,
                          email_hash      VARCHAR(64) NOT NULL UNIQUE,
                          confirm_token   UUID NOT NULL UNIQUE,
                          confirmed_at    TIMESTAMPTZ,
                          invite_token    UUID NOT NULL UNIQUE,
                          invited_at      TIMESTAMPTZ,
                          created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX promo_city_confirmed_idx ON v1.promo (city_id, confirmed_at);
CREATE INDEX promo_city_invited_idx ON v1.promo (city_id, invited_at);