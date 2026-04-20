/*--------------------------------------------------------------------------------------------------------------------*/
/*  messages */

DROP SEQUENCE IF EXISTS v1.messages_seq CASCADE;
DROP TABLE IF EXISTS v1.messages CASCADE;

CREATE SEQUENCE v1.messages_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.messages
(
    id             BIGINT PRIMARY KEY                DEFAULT nextval('v1.messages_seq'::regclass),
    recipient_id   BIGINT                   NOT NULL,
    initiator_id   BIGINT, -- NULL for SYSTEM
    initiator_type VARCHAR(10)              NOT NULL CHECK (initiator_type IN ('USER', 'SYSTEM')),
    content        VARCHAR(2000)            NOT NULL,
    message_type   VARCHAR(20)              NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'UTC'),
    edited_at      TIMESTAMP WITH TIME ZONE,
    answer_to      BIGINT,
    checked        BOOLEAN                  NOT NULL
);

CREATE INDEX IF NOT EXISTS messages_recipient_initiator_idx ON v1.messages(recipient_id, initiator_id);

ALTER TABLE v1.messages
    ADD CONSTRAINT messages_answer_to_fk FOREIGN KEY (answer_to) REFERENCES v1.messages (id);

ALTER TABLE v1.messages
    ADD CONSTRAINT messages_recipient_fk FOREIGN KEY (recipient_id) REFERENCES v1.users (id);

ALTER TABLE v1.messages
    ADD CONSTRAINT messages_initiator_fk FOREIGN KEY (initiator_id) REFERENCES v1.users (id);

/*--------------------------------------------------------------------------------------------------------------------*/