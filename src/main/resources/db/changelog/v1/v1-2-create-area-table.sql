/*--------------------------------------------------------------------------------------------------------------------*/
/* area */

DROP SEQUENCE IF EXISTS v1.AREA_SEQ CASCADE;
DROP TABLE IF EXISTS v1.area CASCADE;

CREATE SEQUENCE v1.AREA_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.area
(
id BIGINT PRIMARY KEY DEFAULT nextval('v1.AREA_SEQ'::regclass),
source_id BIGINT NOT NULL,
name VARCHAR(64) NOT NULL,
okrug VARCHAR(128) NOT NULL,
country VARCHAR(16) NOT NULL
);

/*--------------------------------------------------------------------------------------------------------------------*/