/*--------------------------------------------------------------------------------------------------------------------*/
/*  notification */

CREATE SEQUENCE v1.notifications_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.notifications
(
    id                BIGINT PRIMARY KEY                DEFAULT nextval('v1.notifications_seq'),
    recipient         BIGINT                   NOT NULL, -- кто получил
    type              INTEGER                  NOT NULL, -- 1(PROFILE_VERIFIED), 2(PROFILE_VERIFICATION_LOST), 3(PROFILE_BLOCKED), ...
    block_reason      INTEGER,                           -- ID причины, NULL если не блокировка
    blocked_content   VARCHAR(500),                      -- Отклонённый текст
    moderator_comment VARCHAR(500),                      -- NULL, если модератор не оставил комментарий
    read_at           TIMESTAMP WITH TIME ZONE,          -- NULL = не прочитано
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT notification_recipient_fk FOREIGN KEY (recipient) REFERENCES v1.users (id)
);

COMMENT
ON TABLE v1.notifications IS 'Уведомления пользователей';
COMMENT
ON COLUMN v1.notifications.type IS '1=PROFILE_VERIFIED, 2=PROFILE_VERIFICATION_LOST, 3=PROFILE_BLOCKED, 4=PROFILE_UNBLOCKED, 5=TEXT_ABOUT_ME_APPROVED, 6=TEXT_ABOUT_PARTNER_APPROVED, 7=TEXT_ABOUT_ME_REJECTED, 8=TEXT_ABOUT_PARTNER_REJECTED, 9=PHOTO_REJECTED, 10=PHOTO_DESCRIPTION_REJECTED, 11=PHOTO_APPROVED, 12=VIDEO_APPROVED, 13=VIDEO_REJECTED, 14=SUBSCRIPTION_EXPIRING';
COMMENT
ON COLUMN v1.notifications.read_at IS 'NULL = не прочитано';

CREATE INDEX idx_notifications_recipient ON v1.notifications (recipient);
CREATE INDEX idx_notifications_recipient_read ON v1.notifications (recipient, read_at);

/*--------------------------------------------------------------------------------------------------------------------*/