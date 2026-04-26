/*--------------------------------------------------------------------------------------------------------------------*/
/*  messages */

DROP SEQUENCE IF EXISTS v1.outbox_messages_seq CASCADE;
DROP TABLE IF EXISTS v1.outbox_messages CASCADE;

CREATE SEQUENCE v1.outbox_messages_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.outbox_messages
(
    id                BIGINT PRIMARY KEY                DEFAULT nextval('v1.outbox_messages_seq'::regclass),
    aggregate_id      BIGINT                   NOT NULL,
    aggregate_type    VARCHAR(100)             NOT NULL DEFAULT 'MESSAGE',
    event_type        VARCHAR(100)             NOT NULL,
    payload           JSONB                    NOT NULL,
    client_message_id UUID                     NOT NULL UNIQUE,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'UTC'),
    processed_at      TIMESTAMP WITH TIME ZONE
);

-- Индекс для очистки старых записей
CREATE INDEX IF NOT EXISTS outbox_messages_created_at_idx ON v1.outbox_messages(created_at);

/*--------------------------------------------------------------------------------------------------------------------*/