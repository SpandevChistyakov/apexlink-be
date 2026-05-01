/*--------------------------------------------------------------------------------------------------------------------*/
/*  auto_portrait */

DROP SEQUENCE IF EXISTS v1.auto_portrait_seq CASCADE;
DROP TABLE IF EXISTS v1.auto_portrait CASCADE;

CREATE SEQUENCE v1.auto_portrait_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.auto_portrait
(
    id                      BIGINT PRIMARY KEY                DEFAULT nextval('v1.auto_portrait_seq'::regclass),
    user_id                 BIGINT                   NOT NULL UNIQUE,

    /* === 1. ОБЩЕЕ === */
    hobbies                 VARCHAR(500),
    weekend_ideal           VARCHAR(500),
    cultural_taste          VARCHAR(500),
    current_dream           VARCHAR(500),
    work_passion            VARCHAR(500),

    /* === 2. ГИПОТЕТИЧЕСКОЕ И ФИЛОСОФСКОЕ === */
    chosen_superpower       VARCHAR(500),
    time_travel_destination VARCHAR(500),
    dream_dinner_guest      VARCHAR(500),
    one_rule_as_ruler       VARCHAR(500),

    /* === МЕТАДАННЫЕ === */
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'UTC'),
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'UTC'),
    version                 INTEGER                  NOT NULL DEFAULT 0,

    /* === ОГРАНИЧЕНИЯ И ИНДЕКСЫ === */
    CONSTRAINT fk_auto_portrait_user FOREIGN KEY (user_id)
        REFERENCES v1.users (id),
    CONSTRAINT uk_auto_portrait_user UNIQUE (user_id)
);

CREATE INDEX IF NOT EXISTS auto_portrait_user_id_idx ON v1.auto_portrait(user_id);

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