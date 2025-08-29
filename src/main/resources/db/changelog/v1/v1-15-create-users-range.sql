/*--------------------------------------------------------------------------------------------------------------------*/
/*  range */

DROP SEQUENCE IF EXISTS v1.RANGE_SEQ CASCADE;
DROP TABLE IF EXISTS v1.range CASCADE;

CREATE SEQUENCE v1.RANGE_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.range
(
id BIGINT PRIMARY KEY DEFAULT nextval('v1.RANGE_SEQ'::regclass),
user_id BIGINT NOT NULL UNIQUE,
gender VARCHAR(1) NOT NULL,
city BIGINT,
is_active BOOLEAN NOT NULL DEFAULT TRUE,
birth_date DATE,

  -- массивные поля: сохраняем как jsonb
  languages jsonb,
  goals jsonb,
  sports jsonb,
  na_tele jsonb,

  -- остальные (одиночные) поля: храним как text/varchar
  relations VARCHAR(64),
  children VARCHAR(64),
  education VARCHAR(64),
  finance VARCHAR(64),
  smoking VARCHAR(64),
  alcohol VARCHAR(64),
  zodiac VARCHAR(64),
  eyes VARCHAR(64),
  hair VARCHAR(64),
  pets VARCHAR(64),
  house VARCHAR(64),

  auto BOOLEAN,
  weight INTEGER,
  height INTEGER,
  verified BOOLEAN NOT NULL
);

CREATE INDEX IF NOT EXISTS BIRTH_DATE_IDX ON v1.range(birth_date);

ALTER TABLE v1.range
ADD CONSTRAINT RANGE_USER_FK FOREIGN KEY (user_id) REFERENCES v1.users(id);

ALTER TABLE v1.range
ADD CONSTRAINT RANGE_CITY_FK FOREIGN KEY (city) REFERENCES v1.cities(id);

-- Индексы для быстрого поиска по массивам
CREATE INDEX IF NOT EXISTS idx_users_languages_gin ON v1.users USING gin (languages);
CREATE INDEX IF NOT EXISTS idx_users_goals_gin ON v1.users USING gin (goals);
CREATE INDEX IF NOT EXISTS idx_users_sport_gin ON v1.users USING gin (sports);
CREATE INDEX IF NOT EXISTS idx_users_na_tele_gin ON v1.users USING gin (na_tele);

/*--------------------------------------------------------------------------------------------------------------------*/