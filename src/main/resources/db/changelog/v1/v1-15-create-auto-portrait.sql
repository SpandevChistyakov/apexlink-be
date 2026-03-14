/*--------------------------------------------------------------------------------------------------------------------*/
/*  auto_portrait */

DROP SEQUENCE IF EXISTS v1.auto_portrait_seq CASCADE;
DROP TABLE IF EXISTS v1.auto_portrait CASCADE;

CREATE SEQUENCE v1.auto_portrait_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.auto_portrait
(
    id                         BIGINT PRIMARY KEY                DEFAULT nextval('v1.auto_portrait_seq'::regclass),
    user_id                    BIGINT                   NOT NULL UNIQUE,

    /* === 1. ФУНДАМЕНТ: ПРОШЛОЕ, ОБРАЗОВАНИЕ, МИРОВОЗЗРЕНИЕ === */
    background                 VARCHAR(500),
    world_view                 VARCHAR(500),
    life_motto                 VARCHAR(500),
    formative_event            VARCHAR(500),
    success_definition         VARCHAR(500),

    /* === 2. ЛИЧНОСТЬ: ЧЕРТЫ ХАРАКТЕРА И ПРИНЦИПЫ === */
    strengths                  VARCHAR(500),
    growth_areas               VARCHAR(500),
    valued_qualities_in_others VARCHAR(500),
    forgiveness_boundaries     VARCHAR(500),
    conflict_style             VARCHAR(500),
    communication_formats      VARCHAR(500),

    /* === 3. ПОВСЕДНЕВНОСТЬ: РАБОТА, ОТДЫХ И ПРИВЫЧКИ === */
    work_passion               VARCHAR(500),
    hobbies                    VARCHAR(500),
    energy_sources             VARCHAR(500),
    energy_drains              VARCHAR(500),
    morning_ritual             VARCHAR(500),
    weekend_ideal              VARCHAR(500),
    digital_life               VARCHAR(500),

    /* === 4. ВКУСЫ И ПРЕДПОЧТЕНИЯ: ЧТО МЕНЯ ВДОХНОВЛЯЕТ === */
    cultural_taste             VARCHAR(500),
    food_preferences           VARCHAR(500),
    travel_style               VARCHAR(500),
    special_places             VARCHAR(500),
    sensory_preferences        VARCHAR(500),
    favorite_flowers           VARCHAR(500),

    /* === 5. ЖИЗНЕННЫЙ ОПЫТ И ПОСТУПКИ === */
    proudest_moment            VARCHAR(500),
    adventurous_act            VARCHAR(500),
    childhood_dream            VARCHAR(500),
    current_dream              VARCHAR(500),
    happiness_definition       VARCHAR(500),
    fears                      VARCHAR(500),

    /* === 6. ГИПОТЕТИЧЕСКОЕ И ФИЛОСОФСКОЕ === */
    chosen_superpower          VARCHAR(500),
    time_travel_destination    VARCHAR(500),
    dream_dinner_guest         VARCHAR(500),
    one_rule_as_ruler          VARCHAR(500),

    /* === МЕТАДАННЫЕ === */
    created_at                 TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'UTC'),
    updated_at                 TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'UTC'),
    version                    INTEGER                  NOT NULL DEFAULT 0,

    /* === ОГРАНИЧЕНИЯ И ИНДЕКСЫ === */
    CONSTRAINT fk_auto_portrait_user FOREIGN KEY (user_id)
        REFERENCES v1.users (id) ON DELETE CASCADE,
    CONSTRAINT uk_auto_portrait_user UNIQUE (user_id)
);

CREATE INDEX IF NOT EXISTS AUTO_PORTRAIT_USER_ID_IDX ON v1.auto_portrait(user_id);

COMMENT
ON TABLE v1.auto_portrait IS 'Автопортрет пользователя - расширенная анкета с необязательными полями';
COMMENT
ON COLUMN v1.auto_portrait.user_id IS 'Ссылка на пользователя (ONE_TO_ONE)';
COMMENT
ON COLUMN v1.auto_portrait.created_at IS 'Дата создания записи';
COMMENT
ON COLUMN v1.auto_portrait.updated_at IS 'Дата последнего обновления';
COMMENT
ON COLUMN v1.auto_portrait.version IS 'Версия для оптимистичной блокировки';

/*--------------------------------------------------------------------------------------------------------------------*/