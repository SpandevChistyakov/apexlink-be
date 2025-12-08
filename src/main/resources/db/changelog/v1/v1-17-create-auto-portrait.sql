/*--------------------------------------------------------------------------------------------------------------------*/
/*  auto_portrait */

DROP SEQUENCE IF EXISTS v1.AUTO_PORTRAIT_SEQ CASCADE;
DROP TABLE IF EXISTS v1.auto_portrait CASCADE;

CREATE SEQUENCE v1.AUTO_PORTRAIT_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.auto_portrait
(
    id BIGINT PRIMARY KEY DEFAULT nextval('v1.AUTO_PORTRAIT_SEQ'::regclass),
    user_id BIGINT NOT NULL UNIQUE,

    /* === 1. ФУНДАМЕНТ: ПРОШЛОЕ, ОБРАЗОВАНИЕ, МИРОВОЗЗРЕНИЕ === */
    education VARCHAR(500),
    religion_importance VARCHAR(500),
    life_motto VARCHAR(500),
    formative_event VARCHAR(500),
    success_definition VARCHAR(500),

    /* === 2. ЛИЧНОСТЬ: ЧЕРТЫ ХАРАКТЕРА И ПРИНЦИПЫ === */
    virtues VARCHAR(500),
    flaws VARCHAR(500),
    valued_qualities_in_others VARCHAR(500),
    forgiveness_boundaries VARCHAR(500),
    dealbreakers_in_people VARCHAR(500),
    conflict_style VARCHAR(500),

    /* === 3. ПОВСЕДНЕВНОСТЬ: РАБОТА, ОТДЫХ И ПРИВЫЧКИ === */
    work_passion VARCHAR(500),
    hobbies VARCHAR(500),
    energy_sources_drains VARCHAR(500),
    morning_ritual VARCHAR(500),
    attitude_to_swearing VARCHAR(500),
    opinion_on_tv VARCHAR(500),

    /* === 4. ВКУСЫ И ПРЕДПОЧТЕНИЯ: ЧТО МЕНЯ ВДОХНОВЛЯЕТ === */
    favorite_music VARCHAR(500),
    favorite_movies VARCHAR(500),
    favorite_books VARCHAR(500),
    favorite_food VARCHAR(500),
    nostalgic_food VARCHAR(500),
    favorite_places VARCHAR(500),
    special_places VARCHAR(500),
    favorite_scent VARCHAR(500),
    favorite_flowers VARCHAR(500),

    /* === 5. ЖИЗНЕННЫЙ ОПЫТ И ПОСТУПКИ === */
    most_adventurous_act VARCHAR(500),
    childhood_dream_job VARCHAR(500),
    happiness_definition VARCHAR(500),
    best_in_life VARCHAR(500),
    worst_in_life VARCHAR(500),
    biggest_fear VARCHAR(500),

    /* === 6. ГИПОТЕТИЧЕСКОЕ И ФИЛОСОФСКОЕ === */
    chosen_superpower VARCHAR(500),
    time_travel_destination VARCHAR(500),
    dream_dinner_guest VARCHAR(500),
    one_rule_as_ruler VARCHAR(500),

    /* === МЕТАДАННЫЕ === */
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version INTEGER NOT NULL DEFAULT 0,

    /* === ОГРАНИЧЕНИЯ И ИНДЕКСЫ === */
    CONSTRAINT fk_auto_portrait_user FOREIGN KEY (user_id)
        REFERENCES v1.users(id) ON DELETE CASCADE,
    CONSTRAINT uk_auto_portrait_user UNIQUE (user_id)
);

CREATE INDEX IF NOT EXISTS AUTO_PORTRAIT_USER_ID_IDX ON v1.auto_portrait(user_id);

COMMENT ON TABLE v1.auto_portrait IS 'Автопортрет пользователя - расширенная анкета с необязательными полями';
COMMENT ON COLUMN v1.auto_portrait.user_id IS 'Ссылка на пользователя (ONE_TO_ONE)';
COMMENT ON COLUMN v1.auto_portrait.created_at IS 'Дата создания записи';
COMMENT ON COLUMN v1.auto_portrait.updated_at IS 'Дата последнего обновления';
COMMENT ON COLUMN v1.auto_portrait.version IS 'Версия для оптимистичной блокировки';

/*--------------------------------------------------------------------------------------------------------------------*/