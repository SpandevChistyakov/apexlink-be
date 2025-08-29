/*--------------------------------------------------------------------------------------------------------------------*/
/*  auto_portrait */

DROP SEQUENCE IF EXISTS v1.AUTO_PORTRAIT_SEQ CASCADE;
DROP TABLE IF EXISTS v1.auto_portrait CASCADE;

CREATE SEQUENCE v1.AUTO_PORTRAIT_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.auto_portrait
(
id BIGINT PRIMARY KEY DEFAULT nextval('v1.AUTO_PORTRAIT_SEQ'::regclass),
user_id BIGINT NOT NULL UNIQUE,
education VARCHAR(1000),
music VARCHAR(1000),
films VARCHAR(1000),
books VARCHAR(1000),
dishes VARCHAR(1000),
cities VARCHAR(1000),
flowers VARCHAR(1000),
activities VARCHAR(1000),
places VARCHAR(1000),
best_in_life VARCHAR(1000),
worse_in_life VARCHAR(1000),
qualities_in_people VARCHAR(1000),
can_forgive VARCHAR(1000),
religion VARCHAR(1000),
u_best VARCHAR(1000),
u_worse VARCHAR(1000),
u_work VARCHAR(1000),
avantur_act VARCHAR(1000),
swear VARCHAR(1000)
);

CREATE INDEX IF NOT EXISTS AUTO_PORTRAIT_USER_ID_IDX ON v1.auto_portrait(user_id);

/*--------------------------------------------------------------------------------------------------------------------*/