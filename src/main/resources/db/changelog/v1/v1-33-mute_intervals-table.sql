/*--------------------------------------------------------------------------------------------------------------------*/
/*  mute_intervals */

CREATE SEQUENCE v1.mute_intervals_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.mute_intervals
(
    id           BIGINT PRIMARY KEY DEFAULT nextval('v1.mute_intervals_seq'),
    user_id      BIGINT NOT NULL,          -- чья настройка
    chat_mate_id BIGINT NOT NULL,          -- пользователь, чат с которым заглушен
    mute_until   TIMESTAMP WITH TIME ZONE, -- NULL - заглушен навсегда

    CONSTRAINT mute_intervals_user_fk FOREIGN KEY (user_id) REFERENCES v1.users (id),
    CONSTRAINT mute_intervals_chat_fk FOREIGN KEY (chat_mate_id) REFERENCES v1.users (id),
    CONSTRAINT mute_intervals_unique UNIQUE (user_id, chat_mate_id)
);

COMMENT
ON COLUMN v1.mute_intervals.user_id IS 'Чья настройка';
COMMENT
ON COLUMN v1.mute_intervals.chat_mate_id IS 'UUID отключенного пользователя';

CREATE INDEX mute_intervals_users ON v1.mute_intervals (user_id, chat_mate_id);

/*--------------------------------------------------------------------------------------------------------------------*/