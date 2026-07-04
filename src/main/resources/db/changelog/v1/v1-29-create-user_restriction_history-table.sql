/*--------------------------------------------------------------------------------------------------------------------*/
/*  user_restriction_history */

CREATE SEQUENCE v1.user_restriction_history_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.user_restriction_history
(
    id               BIGINT PRIMARY KEY DEFAULT nextval('v1.user_restriction_history_seq'),
    user_id          BIGINT                   NOT NULL,
    restriction_type INTEGER                  NOT NULL, -- 1(SELF_DELETE), 2(BAN), 3(FREEZE_3), 4(FREEZE_7), 5(FREEZE_21)
    reason           INTEGER                  NOT NULL, -- 1(USER_REQUEST), 2(SPAM_ACCOUNT), 3(FAKE_ACCOUNT), 4(INAPPROPRIATE_BEHAVIOR), 5(UNDERAGE), 6(DUPLICATE_ACCOUNT)
    restricted_until TIMESTAMP WITH TIME ZONE,          -- NULL если SELF_DELETE или вечный BAN
    started_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    ended_at         TIMESTAMP WITH TIME ZONE,          -- NULL = вечный бан или не восстановился после самоудаления
    restricted_by    BIGINT,                            -- NULL если SELF_DELETE
    undone_by        BIGINT,                            -- кто разбанил/восстановил, NULL если истекло само
    undone_at        TIMESTAMP WITH TIME ZONE,

    CONSTRAINT urh_user_fk FOREIGN KEY (user_id) REFERENCES v1.users (id),
    CONSTRAINT urh_restricted_by_fk FOREIGN KEY (restricted_by) REFERENCES v1.users (id),
    CONSTRAINT urh_undone_by_fk FOREIGN KEY (undone_by) REFERENCES v1.users (id)
);

ALTER TABLE v1.user_restriction_history
    ADD CONSTRAINT user_restriction_history_restricted_until_required
        CHECK (
            -- NOT NULL если FREEZE_3, FREEZE_7 или FREEZE_21
            (restriction_type IN (3, 4, 5) AND restricted_until IS NOT NULL) OR
                -- NULL если SELF_DELETE или вечный BAN
            (restriction_type IN (1, 2) AND restricted_until IS NULL)
            );

COMMENT
ON TABLE v1.user_restriction_history IS 'История блокировок, заморозок и удалений пользователей';
COMMENT
ON COLUMN v1.user_restriction_history.restriction_type IS '1=SELF_DELETE, 2=BAN, 3=FREEZE_3, 4=FREEZE_7, 5=FREEZE_21';
COMMENT
ON COLUMN v1.user_restriction_history.reason IS '1=USER_REQUEST, 2=SPAM_ACCOUNT, 3=FAKE_ACCOUNT, 4=INAPPROPRIATE_BEHAVIOR, 5=UNDERAGE, 6=DUPLICATE_ACCOUNT';
COMMENT
ON COLUMN v1.user_restriction_history.ended_at IS 'NULL = вечный бан или не восстановился после самоудаления';
COMMENT
ON COLUMN v1.user_restriction_history.restricted_by IS 'Кто наказал, NULL если SELF_DELETE';
COMMENT
ON COLUMN v1.user_restriction_history.undone_by IS 'Кто разбанил/восстановил, NULL если истекло само';

/*--------------------------------------------------------------------------------------------------------------------*/