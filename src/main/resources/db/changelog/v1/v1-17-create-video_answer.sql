/*--------------------------------------------------------------------------------------------------------------------*/
/*  video_answer */

DROP SEQUENCE IF EXISTS v1.video_answer_seq CASCADE;
DROP TABLE IF EXISTS v1.video_answer CASCADE;

CREATE SEQUENCE v1.video_answer_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.video_answer
(
    id                 BIGINT PRIMARY KEY                DEFAULT nextval('v1.video_answer_seq'::regclass),
    user_id            BIGINT                   NOT NULL,
    file_name          VARCHAR(512)             NOT NULL UNIQUE,
    answer_type        INTEGER,
    video_hash         VARCHAR(128)             NOT NULL UNIQUE,
    file_size          BIGINT                   NOT NULL,
    duration           BIGINT                   NOT NULL,
    has_watermark      BOOLEAN                           DEFAULT FALSE,
    mime_type          VARCHAR(32)              NOT NULL,
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'UTC'),
    ai_verdict         INTEGER,                          -- 1(clean), 2(suspicious), 3(rejected)
    ai_score           DECIMAL(4, 3),                    -- 0.000–1.000
    ai_checked_at      TIMESTAMP WITH TIME ZONE,
    human_verdict      INTEGER,                          -- 1(approved), 2(rejected)
    human_checked_at   TIMESTAMP WITH TIME ZONE,
    human_moderator_id BIGINT,
    locked_by          BIGINT,
    locked_at          TIMESTAMP WITH TIME ZONE,
    appeal_status      INTEGER,                          -- 1(pending), 2(resolved)
    final_status       INTEGER                  NOT NULL -- 1(approved), 2(pending), 3(rejected)
);

ALTER TABLE v1.video_answer
    ADD CONSTRAINT video_answer_to_user_fk FOREIGN KEY (user_id) REFERENCES v1.users (id);
ALTER TABLE v1.video_answer
    ADD CONSTRAINT fk_video_answer_to_human_moderator FOREIGN KEY (human_moderator_id) REFERENCES v1.users (id);

CREATE INDEX idx_video_answer_video_hash ON v1.video_answer (video_hash);
CREATE INDEX video_answer_user_idx ON v1.video_answer (user_id);
CREATE INDEX video_answer_final_status_idx ON v1.video_answer (final_status);
CREATE INDEX video_answer_pending_human_idx ON v1.video_answer (ai_verdict, human_verdict) WHERE ai_verdict = 2 AND human_verdict IS NULL;

/*--------------------------------------------------------------------------------------------------------------------*/