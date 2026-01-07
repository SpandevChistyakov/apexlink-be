/*--------------------------------------------------------------------------------------------------------------------*/
/*  roles */

DROP TABLE IF EXISTS v1.roles CASCADE;
DROP SEQUENCE IF EXISTS v1.ROLES_SEQ CASCADE;

CREATE SEQUENCE v1.ROLES_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.roles
(
    id   BIGINT PRIMARY KEY DEFAULT nextval('v1.ROLES_SEQ'::regclass),
    role VARCHAR(50) NOT NULL UNIQUE
);

/*--------------------------------------------------------------------------------------------------------------------*/
