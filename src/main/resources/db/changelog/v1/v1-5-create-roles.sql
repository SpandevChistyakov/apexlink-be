/*--------------------------------------------------------------------------------------------------------------------*/
/*  roles */

DROP TABLE IF EXISTS v1.roles CASCADE;
DROP SEQUENCE IF EXISTS v1.roles_seq CASCADE;

CREATE SEQUENCE v1.roles_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.roles
(
    id   BIGINT PRIMARY KEY DEFAULT nextval('v1.roles_seq'::regclass),
    role VARCHAR(50) NOT NULL UNIQUE
);

/*--------------------------------------------------------------------------------------------------------------------*/
