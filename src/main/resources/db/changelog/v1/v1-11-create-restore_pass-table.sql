/*--------------------------------------------------------------------------------------------------------------------*/
/*  restore_pass */

DROP SEQUENCE IF EXISTS v1.RESTORE_PASS_SEQ CASCADE;
DROP TABLE IF EXISTS v1.restore_pass CASCADE;

CREATE SEQUENCE v1.RESTORE_PASS_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.restore_pass
(
    id         BIGINT PRIMARY KEY DEFAULT nextval('v1.RESTORE_PASS_SEQ'::regclass),
    user_uuid  UUID                     NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    confirmed  BOOLEAN,
    canceled   BOOLEAN
);

ALTER TABLE v1.restore_pass
    ADD CONSTRAINT restore_pass_to_user_fk FOREIGN KEY (user_uuid) REFERENCES v1.users (uuid_id) ON DELETE CASCADE;

/*--------------------------------------------------------------------------------------------------------------------*/