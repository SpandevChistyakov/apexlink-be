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
area BIGINT NOT NULL
);

ALTER TABLE v1.cities
ADD CONSTRAINT CITY_TO_AREA_FK FOREIGN KEY (area) REFERENCES v1.area(id);

/*--------------------------------------------------------------------------------------------------------------------*/