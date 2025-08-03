/*--------------------------------------------------------------------------------------------------------------------*/
/*  cities */

DROP SEQUENCE IF EXISTS v1.CITIES_SEQ CASCADE;
DROP TABLE IF EXISTS v1.cities CASCADE;

CREATE SEQUENCE v1.CITIES_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.cities
(
id BIGINT PRIMARY KEY DEFAULT nextval('v1.CITIES_SEQ'::regclass),
source_id BIGINT NOT NULL,
name VARCHAR(50) NOT NULL,
area VARCHAR(128) NOT NULL,
okrug VARCHAR(128) NOT NULL,
region VARCHAR(128),
country VARCHAR(16) NOT NULL
);

CREATE INDEX IF NOT EXISTS CITIES_CITY_IDX ON v1.cities(name);
CREATE INDEX IF NOT EXISTS CITIES_AREA_IDX ON v1.cities(area);

/*--------------------------------------------------------------------------------------------------------------------*/