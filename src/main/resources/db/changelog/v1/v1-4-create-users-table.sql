DROP SEQUENCE IF EXISTS v1.users_seq CASCADE;
DROP TABLE IF EXISTS v1.users CASCADE;

CREATE SEQUENCE v1.users_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.users
(
    id                        BIGINT PRIMARY KEY                DEFAULT nextval('v1.users_seq'::regclass),
    phone                     VARCHAR(64) UNIQUE,
    uuid_id                   UUID UNIQUE,
    balance                   INTEGER                  NOT NULL,
    name                      VARCHAR(50),
    email_encrypted           BYTEA,
    email_iv                  BYTEA,
    email_hash                VARCHAR(64) UNIQUE,
    gender                    INTEGER                  NOT NULL,
    avatar                    VARCHAR(64),
    password_hash             VARCHAR(256),
    birth_date                DATE,
    main_city                 BIGINT,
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
    last_active               BIGINT                   NOT NULL,
    hide_from_unregistered    BOOLEAN                  NOT NULL,
    respect_my_age_range      BOOLEAN                  NOT NULL,
    notify_messages           BOOLEAN                  NOT NULL,
    notify_guests             BOOLEAN                  NOT NULL,
    notify_likes              BOOLEAN                  NOT NULL,
    notify_gifts              BOOLEAN                  NOT NULL,
    incognito                 BOOLEAN                  NOT NULL,
    created_at                TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_at                TIMESTAMP WITH TIME ZONE,
    deletion_reason           VARCHAR(50),
    anonymized_at             TIMESTAMP WITH TIME ZONE,
    deleted_by                BIGINT,
    profile_version           INTEGER                           DEFAULT 1,
    photo_access_version      INTEGER                           DEFAULT 1
);

ALTER TABLE v1.users
    ADD CONSTRAINT USER_MAIN_CITY_FK FOREIGN KEY (main_city) REFERENCES v1.cities (id);

ALTER TABLE v1.users
    ADD CONSTRAINT users_deleted_by_fk FOREIGN KEY (deleted_by) REFERENCES v1.users (id);

ALTER TABLE v1.users
    ADD CONSTRAINT del_data_not_null CHECK (deleted_at IS NULL OR
                                            (deletion_reason IS NOT NULL AND
                                             deleted_by IS NOT NULL));

ALTER TABLE v1.users
    ADD CONSTRAINT anonymized_not_null CHECK (anonymized_at IS NOT NULL OR
                                              (name IS NOT NULL AND
                                               birth_date IS NOT NULL AND
                                               email_encrypted IS NOT NULL AND
                                               email_iv IS NOT NULL AND
                                               email_hash IS NOT NULL AND
                                               avatar IS NOT NULL AND
                                               password_hash IS NOT NULL AND
                                               main_city IS NOT NULL));

-- Основной индекс для поиска активных
CREATE INDEX users_active_idx ON v1.users (id) WHERE deleted_at IS NULL;

-- Для джобы анонимизации
CREATE INDEX users_pending_anonymization_idx ON v1.users (deleted_at) WHERE deleted_at IS NOT NULL AND anonymized_at IS NULL;

-- Для аналитики удалений
CREATE INDEX users_deleted_idx ON v1.users (deleted_at, deletion_reason) WHERE deleted_at IS NOT NULL;
