/*--------------------------------------------------------------------------------------------------------------------*/
/*  sound_notification_settings */

CREATE SEQUENCE v1.sound_notification_settings_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.sound_notification_settings
(
    id                   BIGINT PRIMARY KEY DEFAULT nextval('v1.sound_notification_settings_seq'),
    user_id              BIGINT  NOT NULL UNIQUE, -- чья настройка
    notify_chat_messages BOOLEAN NOT NULL,        -- флаг звукового уведомления в чате. Глобальная настройка
    notify_guests        BOOLEAN NOT NULL,        -- флаг звукового уведомления о новом госте
    notify_gifts         BOOLEAN NOT NULL,        -- уведомления о подарках
    notify_support       BOOLEAN NOT NULL,        -- флаг звукового уведомления о новом сообщении в рамках обращения в поддержку
    notify_system        BOOLEAN NOT NULL,        -- флаг звукового уведомления

    CONSTRAINT sound_notification_settings_user_fk FOREIGN KEY (user_id) REFERENCES v1.users (id)
);

COMMENT
ON COLUMN v1.sound_notification_settings.user_id IS 'Чья настройка';
COMMENT
ON COLUMN v1.sound_notification_settings.notify_chat_messages IS 'Флаг звукового уведомления в чате. Глобальная настройка';
COMMENT
ON COLUMN v1.sound_notification_settings.notify_guests IS 'Флаг звукового уведомления о новом госте';
COMMENT
ON COLUMN v1.sound_notification_settings.notify_gifts IS 'Флаг звукового уведомления о новом подарке';
COMMENT
ON COLUMN v1.sound_notification_settings.notify_support IS 'Флаг звукового уведомления о новом сообщении в рамках обращения в поддержку';
COMMENT
ON COLUMN v1.sound_notification_settings.notify_system IS 'Флаг звукового уведомления от системы. Например в случае жалобы/блокировки аккаунта';

CREATE INDEX idx_sound_notification_settings_user ON v1.sound_notification_settings (user_id);

/*--------------------------------------------------------------------------------------------------------------------*/