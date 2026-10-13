/*--------------------------------------------------------------------------------------------------------------------*/
/*  user_photos */

DROP SEQUENCE IF EXISTS v1.user_photos_seq CASCADE;
DROP TABLE IF EXISTS v1.user_photos CASCADE;

CREATE SEQUENCE v1.user_photos_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.user_photos
(
    id                 BIGINT PRIMARY KEY                DEFAULT nextval('v1.user_photos_seq'::regclass),
    user_id            BIGINT                   NOT NULL,
    dir                VARCHAR(64)              NOT NULL,
    s3_key             VARCHAR(255),                                -- папка: rootDir/photoId
    extension          VARCHAR(10),
    photo_hash         VARCHAR(64) UNIQUE,                          -- nullable: хэш считается асинхронно
    uploaded_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    is_avatar          BOOLEAN                  NOT NULL,
    description        VARCHAR(50),
    status             INTEGER                  NOT NULL DEFAULT 4, -- 1 = UPLOADING; 2 = UPLOADED; 3 = PROCESSING; 4 = PROCESSED; 5 = FAILED
    ai_verdict         INTEGER,
    ai_score           DECIMAL(4, 3),
    ai_checked_at      TIMESTAMP WITH TIME ZONE,
    human_verdict      INTEGER,
    human_checked_at   TIMESTAMP WITH TIME ZONE,
    human_moderator_id BIGINT,
    locked_by          BIGINT,
    locked_at          TIMESTAMP WITH TIME ZONE,
    appeal_status      INTEGER,
    final_status       INTEGER                  NOT NULL,
    verified           BOOLEAN                  NOT NULL DEFAULT FALSE,
    for_verification   BOOLEAN                  NOT NULL DEFAULT FALSE
);

ALTER TABLE v1.user_photos
    ADD CONSTRAINT fk_user_photos_to_user FOREIGN KEY (user_id) REFERENCES v1.users (id);
ALTER TABLE v1.user_photos
    ADD CONSTRAINT fk_user_photos_to_human_moderator FOREIGN KEY (human_moderator_id) REFERENCES v1.users (id);

ALTER TABLE v1.user_photos
    ADD CONSTRAINT uq_user_photos_user_dir UNIQUE (user_id, dir);

CREATE UNIQUE INDEX idx_user_photos_one_avatar_per_user ON v1.user_photos (user_id) WHERE is_avatar = true;
CREATE INDEX idx_user_photos_photo_hash ON v1.user_photos (photo_hash);
CREATE INDEX user_photos_user_idx ON v1.user_photos (user_id);
CREATE INDEX user_photos_final_status_idx ON v1.user_photos (final_status);
CREATE INDEX user_photos_verified_idx ON v1.user_photos (verified);
CREATE INDEX user_photos_pending_human_idx ON v1.user_photos (ai_verdict, human_verdict) WHERE ai_verdict = 2 AND human_verdict IS NULL;
CREATE INDEX idx_user_photos_status ON v1.user_photos (status);

/*--------------------------------------------------------------------------------------------------------------------*/