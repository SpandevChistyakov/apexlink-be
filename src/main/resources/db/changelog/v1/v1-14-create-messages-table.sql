/*--------------------------------------------------------------------------------------------------------------------*/
/*  messages */

DROP SEQUENCE IF EXISTS v1.messages_seq CASCADE;
DROP TABLE IF EXISTS v1.messages CASCADE;

CREATE SEQUENCE v1.messages_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.messages
(
    id                BIGINT PRIMARY KEY                DEFAULT nextval('v1.messages_seq'::regclass),
    recipient_id      BIGINT                   NOT NULL,
    initiator_id      BIGINT, -- NULL for SYSTEM
    client_message_id UUID                     NOT NULL UNIQUE,
    initiator_type    INTEGER                  NOT NULL,
    content           VARCHAR(2000)            NOT NULL,
    message_type      INTEGER                  NOT NULL,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'UTC'),
    edited_at         TIMESTAMP WITH TIME ZONE,
    answer_to         BIGINT,
    checked           BOOLEAN                  NOT NULL
);

-- Индексы для поиска сообщений пользователя
CREATE INDEX IF NOT EXISTS messages_recipient_id_idx ON v1.messages(recipient_id);
CREATE INDEX IF NOT EXISTS messages_initiator_id_idx ON v1.messages(initiator_id);
CREATE INDEX IF NOT EXISTS messages_recipient_initiator_idx ON v1.messages(recipient_id, initiator_id);
CREATE INDEX IF NOT EXISTS client_message_id_idx ON v1.messages(client_message_id);

-- Составной индекс для DISTINCT ON (предпросмотр чатов)
CREATE INDEX IF NOT EXISTS messages_chat_created_idx
    ON v1.messages(LEAST(recipient_id, initiator_id),
    GREATEST(recipient_id, initiator_id),
    created_at DESC);

-- Внешние ключи
ALTER TABLE v1.messages
    ADD CONSTRAINT messages_answer_to_fk FOREIGN KEY (answer_to) REFERENCES v1.messages (id);

ALTER TABLE v1.messages
    ADD CONSTRAINT messages_recipient_fk FOREIGN KEY (recipient_id) REFERENCES v1.users (id);

ALTER TABLE v1.messages
    ADD CONSTRAINT messages_initiator_fk FOREIGN KEY (initiator_id) REFERENCES v1.users (id);

-- CHECK ограничение (initiator_type = 2 это система)
ALTER TABLE v1.messages
    ADD CONSTRAINT check_initiator CHECK (initiator_type = 2 OR initiator_id IS NOT NULL);

/*--------------------------------------------------------------------------------------------------------------------*/