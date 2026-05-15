-- ============================================================
-- СХЕМА: v1
-- ТАБЛИЦА: users (универсальная таблица для всех типов пользователей)
-- ============================================================

DROP SEQUENCE IF EXISTS v1.users_seq CASCADE;
DROP TABLE IF EXISTS v1.users CASCADE;

CREATE SEQUENCE v1.users_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.users
(
    -- ========================================================
    -- 1. ОБЩИЕ ПОЛЯ (для всех типов пользователей)
    -- ========================================================
    id                        BIGINT PRIMARY KEY                DEFAULT nextval('v1.users_seq'::regclass),
    phone_encrypted           BYTEA,
    phone_iv                  BYTEA,
    phone_hash                VARCHAR(64) UNIQUE,
    uuid_id                   UUID UNIQUE              NOT NULL,
    name                      VARCHAR(50),
    gender                    INTEGER,
    birth_date                DATE,
    main_city                 BIGINT,
    email_encrypted           BYTEA,
    email_iv                  BYTEA,
    email_hash                VARCHAR(64) UNIQUE,
    password_hash             VARCHAR(256),
    access_type               INTEGER                  NOT NULL,               -- APP_USER, MODERATOR, SUPPORT, ADMIN, SUPER_ADMIN
    avatar                    VARCHAR(64),
    created_at                TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_at                TIMESTAMP WITH TIME ZONE,
    deletion_reason           INTEGER,
    anonymized_at             TIMESTAMP WITH TIME ZONE,
    deleted_by                BIGINT,                                          -- FK на users(id)
    profile_version           INTEGER                           DEFAULT 1,
    photo_access_version      INTEGER                           DEFAULT 1,

    -- ========================================================
    -- 2. ПОЛЯ ТОЛЬКО ДЛЯ APP_USER (обычный пользователь знакомств)
    -- ========================================================
    balance                   INTEGER                  NOT NULL,               -- монеты (NULL для сотрудников)
    readiness_statuses        VARCHAR(64),                                     -- готовность к активности
    readiness_statuses_set_at TIMESTAMP WITH TIME ZONE,                        -- время установки статуса готовности
    about_me                  VARCHAR(1000),                                   -- о себе
    about_partner             VARCHAR(1000),                                   -- о партнере
    partner_age_from          INTEGER                  NOT NULL,               -- искомый возраст от
    partner_age_to            INTEGER                  NOT NULL,               -- искомый возраст до
    goal                      INTEGER,                                         -- цель знакомства
    attachment_type           INTEGER,                                         -- тип привязанности (только для алгоритма)
    conflict_style            INTEGER,                                         -- поведение в конфликте (только для алгоритма)
    communication_format      INTEGER,                                         -- удобные форматы общения
    travel_style              INTEGER,                                         -- какой тип отдыха вам ближе
    humor_style               INTEGER,                                         -- какой юмор вам ближе
    social_energy             INTEGER,                                         -- как вы восстанавливаете силы
    planning_style            INTEGER,                                         -- как вы относитесь к планам
    life_pace                 INTEGER,                                         -- жизненный ритм
    languages                 VARCHAR(512),                                    -- языки
    interests                 VARCHAR(512),                                    -- интересы
    professions               VARCHAR(256),                                    -- профессии
    children                  INTEGER,                                         -- дети
    smoking                   INTEGER,                                         -- курение
    alcohol                   INTEGER,                                         -- алкоголь
    pets                      INTEGER,                                         -- животные
    premium                   TIMESTAMP WITH TIME ZONE          DEFAULT NOW(), -- дата окончания премиума
    last_active               BIGINT                   NOT NULL,               -- последняя активность (timestamp)
    hide_from_unregistered    BOOLEAN                  NOT NULL,               -- скрыть от незарегистрированных
    respect_my_age_range      BOOLEAN                  NOT NULL,               -- учитывать возрастной диапазон
    notify_messages           BOOLEAN                  NOT NULL,               -- уведомления о сообщениях
    notify_guests             BOOLEAN                  NOT NULL,               -- уведомления о гостях
    notify_likes              BOOLEAN                  NOT NULL,               -- уведомления о лайках
    notify_gifts              BOOLEAN                  NOT NULL,               -- уведомления о подарках
    incognito                 BOOLEAN                  NOT NULL,               -- режим инкогнито
    verified                  BOOLEAN                                          -- статус верификации профиля
);

-- ============================================================
-- FOREIGN KEY
-- ============================================================
ALTER TABLE v1.users
    ADD CONSTRAINT user_main_city_fk FOREIGN KEY (main_city) REFERENCES v1.cities (id);

ALTER TABLE v1.users
    ADD CONSTRAINT users_deleted_by_fk FOREIGN KEY (deleted_by) REFERENCES v1.users (id);

-- ============================================================
-- CHECK CONSTRAINTS
-- ============================================================

-- 1. Удаление: если deleted_at заполнен, то причина и удаливший тоже должны быть
ALTER TABLE v1.users
    ADD CONSTRAINT del_data_not_null CHECK (
        deleted_at IS NULL OR
        (deletion_reason IS NOT NULL AND deleted_by IS NOT NULL)
        );

-- 2. Анонимизация: если не анонимизирован, то все персональные поля должны быть заполнены
ALTER TABLE v1.users
    ADD CONSTRAINT anonymized_not_null CHECK (
        anonymized_at IS NOT NULL OR
        (name IS NOT NULL AND
         birth_date IS NOT NULL AND
         gender IS NOT NULL AND
         email_encrypted IS NOT NULL AND
         email_iv IS NOT NULL AND
         email_hash IS NOT NULL AND
         avatar IS NOT NULL AND
         password_hash IS NOT NULL AND
         main_city IS NOT NULL)
        );

-- Проверка для не анонимизированных APP_USER
ALTER TABLE v1.users
    ADD CONSTRAINT app_user_fields_check CHECK (
        access_type <> 1 OR anonymized_at IS NOT NULL OR
        (partner_age_from >= 18 AND
         partner_age_to <= 99 AND
         partner_age_to >= partner_age_from AND
         premium IS NOT NULL AND
         verified IS NOT NULL AND
         last_active > 0)
        );

-- ============================================================
-- ИНДЕКСЫ
-- ============================================================

-- 1. Для поиска по email при логине (основной)
CREATE INDEX users_email_hash_idx ON v1.users (email_hash) WHERE deleted_at IS NULL;

-- 2. Для поиска активных пользователей (админка, проверки)
CREATE INDEX users_active_idx ON v1.users (id) WHERE deleted_at IS NULL;

-- 3. Для анонимизации (чистильщик удаленных)
CREATE INDEX users_pending_anonymization_idx ON v1.users (deleted_at) WHERE deleted_at IS NOT NULL AND anonymized_at IS NULL;

-- 4. Для аналитики
CREATE INDEX users_deleted_idx ON v1.users (deleted_at, deletion_reason) WHERE deleted_at IS NOT NULL;

-- ============================================================
-- Ограничение: только один активный супер администратор
-- ============================================================
CREATE UNIQUE INDEX users_one_super_admin_idx
    ON v1.users ((access_type = 5))
WHERE access_type = 5 AND deleted_at IS NULL;

COMMENT
ON INDEX v1.users_one_super_admin_idx IS 'Обеспечивает существование только одного активного супер администратора';

COMMENT
ON COLUMN v1.users.access_type IS '1=APP_USER, 2=MODERATOR, 3=SUPPORT, 4=ADMIN, 5=SUPER_ADMIN';
