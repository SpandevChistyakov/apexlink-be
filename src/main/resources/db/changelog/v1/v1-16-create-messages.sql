/*--------------------------------------------------------------------------------------------------------------------*/
/*  messages */

DROP SEQUENCE IF EXISTS v1.MESSAGES_SEQ CASCADE;
DROP TABLE IF EXISTS v1.messages CASCADE;

CREATE SEQUENCE v1.MESSAGES_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.messages
(
    id         BIGINT PRIMARY KEY                DEFAULT nextval('v1.MESSAGES_SEQ'::regclass),
    to_user    BIGINT,
    from_user  BIGINT,
    message    VARCHAR(2000)            NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'UTC'),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'UTC'),
    answer_to  BIGINT
);

CREATE INDEX IF NOT EXISTS MESSAGES_TO_USER_FROM_USER_IDX ON v1.messages(to_user, from_user);

ALTER TABLE v1.messages
    ADD CONSTRAINT MESSAGES_ANSWER_TO_FK FOREIGN KEY (answer_to) REFERENCES v1.messages (id) ON DELETE SET NULL;

ALTER TABLE v1.messages
    ADD CONSTRAINT MESSAGES_TO_USER_FK FOREIGN KEY (to_user) REFERENCES v1.users (id) ON DELETE SET NULL;
ALTER TABLE v1.messages
    ADD CONSTRAINT MESSAGES_FROM_USER_FK FOREIGN KEY (from_user) REFERENCES v1.users (id) ON DELETE SET NULL;

/*--------------------------------------------------------------------------------------------------------------------*/