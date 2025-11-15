DROP SEQUENCE IF EXISTS v1.USERS_SEQ CASCADE;
DROP TABLE IF EXISTS v1.users CASCADE;

CREATE SEQUENCE v1.USERS_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.users
(
  id BIGINT PRIMARY KEY DEFAULT nextval('v1.USERS_SEQ'::regclass),
  phone VARCHAR(64) UNIQUE,
  uuid_id UUID UNIQUE,
  balance INTEGER NOT NULL,
  name VARCHAR(50) NOT NULL,
  email VARCHAR(64) NOT NULL UNIQUE,
  gender VARCHAR(1) NOT NULL,
  avatar VARCHAR(64) NOT NULL,
  pass VARCHAR(256) NOT NULL,
  last_active BIGINT NOT NULL,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  birth_date DATE,
  main_city BIGINT NOT NULL,
  status VARCHAR(250),
  about_me VARCHAR(1500),
  about_partner VARCHAR(1500),

  -- массивные поля: сохраняем как jsonb
  languages jsonb,
  goals jsonb,
  interests jsonb,
  sports jsonb,
  body_features jsonb,
  activities jsonb,

  -- остальные (одиночные) поля: храним как text/varchar
  relations VARCHAR(64),
  children VARCHAR(64),
  education VARCHAR(64),
  wealth VARCHAR(64),
  smoking VARCHAR(64),
  alcohol VARCHAR(64),
  zodiac VARCHAR(64),
  eyes VARCHAR(64),
  hair VARCHAR(64),
  pets VARCHAR(64),
  house VARCHAR(64),

  college VARCHAR(128),
  year_of_issue INTEGER,
  job_title VARCHAR(128),
  auto BOOLEAN,
  weight INTEGER,
  height INTEGER,
  body VARCHAR(64),
  premium TIMESTAMP NOT NULL DEFAULT NOW(),
  vip TIMESTAMP NOT NULL DEFAULT NOW(),
  verified BOOLEAN NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  deactivated_at TIMESTAMP,
  refresh_token VARCHAR(1024),
  token_expires TIMESTAMP
);

ALTER TABLE v1.users
  ADD CONSTRAINT token_expires_required CHECK (refresh_token IS NULL OR token_expires IS NOT NULL);

  ALTER TABLE v1.users
  ADD CONSTRAINT USER_MAIN_CITY_FK FOREIGN KEY (main_city) REFERENCES v1.cities(id);
