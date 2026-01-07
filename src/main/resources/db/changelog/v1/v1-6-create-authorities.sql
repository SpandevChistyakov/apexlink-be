/*--------------------------------------------------------------------------------------------------------------------*/
/*  authorities */

DROP TABLE IF EXISTS v1.authorities CASCADE;
DROP SEQUENCE IF EXISTS v1.AUTHORITIES_SEQ CASCADE;

CREATE SEQUENCE v1.AUTHORITIES_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.authorities
(
    id        BIGINT PRIMARY KEY DEFAULT nextval('v1.AUTHORITIES_SEQ'::regclass),
    authority VARCHAR(50) NOT NULL UNIQUE
);

/*--------------------------------------------------------------------------------------------------------------------*/
