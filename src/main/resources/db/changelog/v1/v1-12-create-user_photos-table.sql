/*--------------------------------------------------------------------------------------------------------------------*/
/*  user_photos */

DROP SEQUENCE IF EXISTS v1.user_photos_seq CASCADE;
DROP TABLE IF EXISTS v1.user_photos CASCADE;

CREATE SEQUENCE v1.user_photos_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.user_photos
(
    id                 BIGINT PRIMARY KEY DEFAULT nextval('v1.user_photos_seq'::regclass),
    user_id            BIGINT                   NOT NULL,
    dir                VARCHAR(64)              NOT NULL,
    extension          VARCHAR(10),
    photo_hash         VARCHAR(64)              NOT NULL UNIQUE,
    uploaded_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    is_avatar          BOOLEAN                  NOT NULL,
    description        VARCHAR(50),
    ai_verdict         INTEGER,                           -- 1(clean), 2(suspicious), 3(rejected)
    ai_score           DECIMAL(4, 3),                     -- 0.000–1.000
    ai_checked_at      TIMESTAMP WITH TIME ZONE,
    human_verdict      INTEGER,                           -- 1(approved), 2(rejected)
    human_checked_at   TIMESTAMP WITH TIME ZONE,
    human_moderator_id BIGINT,
    appeal_status      INTEGER,                           -- 1(pending), 2(resolved)
    final_status       INTEGER                  NOT NULL  -- 1(approved), 2(pending), 3(rejected)
);

ALTER TABLE v1.user_photos
    ADD CONSTRAINT fk_user_photos_to_user FOREIGN KEY (user_id) REFERENCES v1.users (id);
ALTER TABLE v1.user_photos
    ADD CONSTRAINT fk_user_photos_to_human_moderator FOREIGN KEY (human_moderator_id) REFERENCES v1.users (id);

ALTER TABLE v1.user_photos
    ADD CONSTRAINT uq_user_photos_user_dir UNIQUE (user_id, dir);

CREATE INDEX idx_user_photos_photo_hash ON v1.user_photos (photo_hash);
CREATE INDEX user_photos_user_idx ON v1.user_photos (user_id);
CREATE INDEX user_photos_final_status_idx ON v1.user_photos (final_status);
CREATE INDEX user_photos_pending_human_idx ON v1.user_photos (ai_verdict, human_verdict) WHERE ai_verdict = 2 AND human_verdict IS NULL;

/*--------------------------------------------------------------------------------------------------------------------*/