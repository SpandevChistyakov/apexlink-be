/*--------------------------------------------------------------------------------------------------------------------*/
/*  favorites */

CREATE SEQUENCE v1.moderation_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.moderation
(
    id                 BIGINT PRIMARY KEY                DEFAULT nextval('v1.moderation_seq'),
    user_id            BIGINT                   NOT NULL,
    field_name         INTEGER                  NOT NULL,
    content_hash       VARCHAR(64)              NOT NULL, -- SHA-256
    ai_verdict         INTEGER,                           -- 1(clean), 2(suspicious), 3(rejected)
    ai_score           DECIMAL(4, 3),                     -- 0.000–1.000
    ai_checked_at      TIMESTAMP WITH TIME ZONE,
    human_verdict      INTEGER,                           -- 1(approved), 2(rejected)
    human_checked_at   TIMESTAMP WITH TIME ZONE,
    human_moderator_id BIGINT,
    locked_by          BIGINT,
    locked_at          TIMESTAMP WITH TIME ZONE,
    appeal_status      INTEGER,                           -- 1(pending), 2(resolved)
    final_status       INTEGER                  NOT NULL, -- 1(approved), 2(pending), 3(rejected)
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT moderation_user_field_fk
        FOREIGN KEY (user_id) REFERENCES v1.users (id),
    CONSTRAINT moderation_human_fk
        FOREIGN KEY (human_moderator_id) REFERENCES v1.users (id),
    CONSTRAINT moderation_locked_by_fk
        FOREIGN KEY (locked_by) REFERENCES v1.users (id),
    CONSTRAINT moderation_user_field_unique UNIQUE (user_id, field_name)
);

COMMENT
ON COLUMN v1.moderation.field_name IS '1=ABOUT_ME, 2=ABOUT_PARTNER, 3=HOBBIES, 4=WEEKEND_IDEAL, 5=CULTURAL_TASTE, 6=CURRENT_DREAM, 7=WORK_PASSION, 8=CHOSEN_SUPER_POWER, 9=TIME_TRAVEL_DESTINATION, 10=DREAM_DINNER_GUEST, 11=ONE_RULE_AS_RULER';
COMMENT
ON COLUMN v1.moderation.ai_verdict IS '1=clean, 2=suspicious, 3=rejected';
COMMENT
ON COLUMN v1.moderation.human_verdict IS '1=approved, 2=rejected';
COMMENT
ON COLUMN v1.moderation.appeal_status IS '1=pending, 2=resolved';
COMMENT
ON COLUMN v1.moderation.final_status IS '1=approved, 2=pending, 3=rejected';

CREATE INDEX moderation_user_idx ON v1.moderation (user_id);
CREATE INDEX moderation_final_status_idx ON v1.moderation (final_status);
CREATE INDEX moderation_pending_human_idx ON v1.moderation (ai_verdict, human_verdict) WHERE ai_verdict = 2 AND human_verdict IS NULL;

/*--------------------------------------------------------------------------------------------------------------------*/