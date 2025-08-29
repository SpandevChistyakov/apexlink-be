/*--------------------------------------------------------------------------------------------------------------------*/
/*  lenta */

DROP SEQUENCE IF EXISTS v1.LENTA_SEQ CASCADE;
DROP TABLE IF EXISTS v1.lenta CASCADE;

CREATE SEQUENCE v1.LENTA_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.lenta
(
id BIGINT PRIMARY KEY DEFAULT nextval('v1.LENTA_SEQ'::regclass),
user_id BIGINT NOT NULL,
photo_id BIGINT NOT NULL,
unit VARCHAR(16) NOT NULL,
unit_id BIGINT NOT NULL
);

CREATE INDEX IF NOT EXISTS UNIT_ID_IDX ON v1.lenta(unit_id);

ALTER TABLE v1.lenta
ADD CONSTRAINT LENTA_USER_FK FOREIGN KEY (user_id) REFERENCES v1.users(id);

/*--------------------------------------------------------------------------------------------------------------------*/