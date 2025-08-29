/*--------------------------------------------------------------------------------------------------------------------*/
/*  uuid_ctl */

DROP SEQUENCE IF EXISTS v1.UNIQUE_CTL_SEQ CASCADE;
DROP TABLE IF EXISTS v1.uuid_ctl CASCADE;

CREATE SEQUENCE v1.UNIQUE_CTL_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.uuid_ctl
(
id BIGINT PRIMARY KEY DEFAULT nextval('v1.UNIQUE_CTL_SEQ'::regclass),
uuid UUID UNIQUE NOT NULL
);

/*--------------------------------------------------------------------------------------------------------------------*/