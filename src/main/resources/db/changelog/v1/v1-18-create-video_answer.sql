/*--------------------------------------------------------------------------------------------------------------------*/
/*  video_answer */

DROP SEQUENCE IF EXISTS v1.video_answer_seq CASCADE;
DROP TABLE IF EXISTS v1.video_answer CASCADE;

CREATE SEQUENCE v1.video_answer_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.video_answer
(
    id            BIGINT PRIMARY KEY                DEFAULT nextval('v1.video_answer_seq'::regclass),
    user_id       BIGINT                   NOT NULL,
    file_name     VARCHAR(512)             NOT NULL UNIQUE,
    answer_type   INTEGER,
    video_hash    VARCHAR(128)             NOT NULL UNIQUE,
    file_size     BIGINT                   NOT NULL,
    duration      BIGINT                   NOT NULL,
    has_watermark BOOLEAN,
    mime_type     VARCHAR(32)              NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'UTC')
);

CREATE INDEX video_answer_user_idx ON v1.video_answer (user_id);

ALTER TABLE v1.video_answer
    ADD CONSTRAINT video_answer_to_user_fk FOREIGN KEY (user_id) REFERENCES v1.users (id) ON DELETE CASCADE;

/*--------------------------------------------------------------------------------------------------------------------*/