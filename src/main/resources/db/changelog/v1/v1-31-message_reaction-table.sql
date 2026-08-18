/*--------------------------------------------------------------------------------------------------------------------*/
/*  message_reactions */

CREATE SEQUENCE v1.message_reactions_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.message_reactions
(
    id         BIGINT PRIMARY KEY                DEFAULT nextval('v1.message_reactions_seq'),
    author     BIGINT                   NOT NULL, -- кто отправил
    message    UUID                     NOT NULL, -- ссылка на сообщение
    emoji      VARCHAR(10)              NOT NULL, -- emoji
    read_at    TIMESTAMP WITH TIME ZONE,          -- NULL = не прочитано
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT message_reactions_author_fk FOREIGN KEY (author) REFERENCES v1.users (id),
    CONSTRAINT message_reactions_message_fk FOREIGN KEY (message) REFERENCES v1.messages (client_message_id) ON DELETE CASCADE
);

COMMENT
ON COLUMN v1.message_reactions.read_at IS 'NULL = не просмотрено';

ALTER TABLE v1.message_reactions
    ADD CONSTRAINT unique_message_reaction UNIQUE (author, message, emoji);

CREATE INDEX idx_message_reactions_message ON v1.message_reactions (message);

/*--------------------------------------------------------------------------------------------------------------------*/