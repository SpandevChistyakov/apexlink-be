/*--------------------------------------------------------------------------------------------------------------------*/
/*  photo_description_moderation */

CREATE SEQUENCE v1.photo_description_moderation_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.photo_description_moderation
(
    id                 BIGINT PRIMARY KEY                DEFAULT nextval('v1.photo_description_moderation_seq'),
    user_photo_id      BIGINT                   NOT NULL,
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

    CONSTRAINT pdm_user_photo_fk FOREIGN KEY (user_photo_id) REFERENCES v1.user_photos (id) ON DELETE CASCADE,
    CONSTRAINT pdm_human_fk FOREIGN KEY (human_moderator_id) REFERENCES v1.users (id),
    CONSTRAINT pdm_locked_by_fk FOREIGN KEY (locked_by) REFERENCES v1.users (id),
    CONSTRAINT pdm_unique UNIQUE (user_photo_id)
);

COMMENT
ON COLUMN v1.photo_description_moderation.ai_verdict IS '1=clean, 2=suspicious, 3=rejected';
COMMENT
ON COLUMN v1.photo_description_moderation.human_verdict IS '1=approved, 2=rejected';
COMMENT
ON COLUMN v1.photo_description_moderation.appeal_status IS '1=pending, 2=resolved';
COMMENT
ON COLUMN v1.photo_description_moderation.final_status IS '1=approved, 2=pending, 3=rejected';

CREATE INDEX pdm_user_photo_idx ON v1.photo_description_moderation (user_photo_id);
CREATE INDEX pdm_final_status_idx ON v1.photo_description_moderation (final_status);
CREATE INDEX pdm_pending_human_idx ON v1.photo_description_moderation (ai_verdict, human_verdict) WHERE ai_verdict = 2 AND human_verdict IS NULL;

/*--------------------------------------------------------------------------------------------------------------------*/