/*--------------------------------------------------------------------------------------------------------------------*/
/*  users */

DROP SEQUENCE IF EXISTS v1.USERS_SEQ CASCADE;
DROP TABLE IF EXISTS v1.users CASCADE;

CREATE SEQUENCE v1.USERS_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.users
(
id BIGINT PRIMARY KEY DEFAULT nextval('v1.USERS_SEQ'::regclass),
phone VARCHAR(64) UNIQUE,
login VARCHAR(20) UNIQUE,
name VARCHAR(50),
email VARCHAR(64) NOT NULL UNIQUE,
gender VARCHAR(1) NOT NULL,
avatar VARCHAR(64) NOT NULL,
city BIGINT,
pass VARCHAR(256) NOT NULL,
last_active TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
is_active BOOLEAN NOT NULL DEFAULT TRUE,
birth_date DATE,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
deactivated_at TIMESTAMP,
refresh_token VARCHAR(1024),
token_expires TIMESTAMP
);

CREATE INDEX IF NOT EXISTS LAST_ACTIVE_IDX ON v1.users(last_active);
CREATE INDEX IF NOT EXISTS BIRTH_DATE_IDX ON v1.users(birth_date);

ALTER TABLE v1.users
ADD CONSTRAINT USER_CITY_FK FOREIGN KEY (city) REFERENCES v1.cities(id);

ALTER TABLE v1.users
ADD CONSTRAINT token_expires_required CHECK (refresh_token IS NULL OR token_expires IS NOT NULL);

/*--------------------------------------------------------------------------------------------------------------------*/