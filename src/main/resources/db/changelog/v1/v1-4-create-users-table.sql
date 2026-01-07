DROP SEQUENCE IF EXISTS v1.USERS_SEQ CASCADE;
DROP TABLE IF EXISTS v1.users CASCADE;

CREATE SEQUENCE v1.USERS_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.users
(
    id                        BIGINT PRIMARY KEY                DEFAULT nextval('v1.USERS_SEQ'::regclass),
    phone                     VARCHAR(64) UNIQUE,
    uuid_id                   UUID UNIQUE,
    balance                   INTEGER                  NOT NULL,
    name                      VARCHAR(50)              NOT NULL,
    email                     VARCHAR(64)              NOT NULL UNIQUE,
    gender                    INTEGER                  NOT NULL,
    avatar                    VARCHAR(64)              NOT NULL,
    pass                      VARCHAR(256)             NOT NULL,
    last_active               BIGINT                   NOT NULL,
    birth_date                DATE,
    main_city                 BIGINT                   NOT NULL,
    readiness_statuses        VARCHAR(64),
    readiness_statuses_set_at TIMESTAMP WITH TIME ZONE,
    about_me                  VARCHAR(1000),
    about_partner             VARCHAR(1000),
    partner_age_from          INTEGER                  NOT NULL,
    partner_age_to            INTEGER                  NOT NULL,
    goals                     VARCHAR(64),
    languages                 VARCHAR(512),
    interests                 VARCHAR(512),
    professions               VARCHAR(256),
    relations                 INTEGER,
    children                  INTEGER,
    smoking                   INTEGER,
    alcohol                   INTEGER,
    pets                      INTEGER,
    premium                   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    is_active                 BOOLEAN                  NOT NULL DEFAULT TRUE,
    verified                  BOOLEAN                  NOT NULL,
    hide_from_unregistered    BOOLEAN                  NOT NULL,
    hide_from_unverified      BOOLEAN                  NOT NULL,
    respect_my_age_range      BOOLEAN                  NOT NULL,
    notify_messages           BOOLEAN                  NOT NULL,
    notify_guests             BOOLEAN                  NOT NULL,
    notify_likes              BOOLEAN                  NOT NULL,
    notify_gifts              BOOLEAN                  NOT NULL,
    incognito                 BOOLEAN                  NOT NULL,
    created_at                TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deactivated_at            TIMESTAMP WITH TIME ZONE,
    refresh_token             VARCHAR(1024),
    token_expires             TIMESTAMP WITH TIME ZONE,
    profile_version           INTEGER                           DEFAULT 1,
    photo_access_version      INTEGER                           DEFAULT 1
);

ALTER TABLE v1.users
DROP
CONSTRAINT IF EXISTS hide_from_unverified_requires_verification,
ADD CONSTRAINT hide_from_unverified_requires_verification_check CHECK (NOT hide_from_unverified OR verified);

ALTER TABLE v1.users
    ADD CONSTRAINT token_expires_required CHECK (refresh_token IS NULL OR token_expires IS NOT NULL);

ALTER TABLE v1.users
    ADD CONSTRAINT USER_MAIN_CITY_FK FOREIGN KEY (main_city) REFERENCES v1.cities (id);
