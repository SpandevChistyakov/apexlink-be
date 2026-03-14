/*--------------------------------------------------------------------------------------------------------------------*/
/*  user_photos */

DROP SEQUENCE IF EXISTS v1.user_photos_seq CASCADE;
DROP TABLE IF EXISTS v1.user_photos CASCADE;

CREATE SEQUENCE v1.user_photos_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.user_photos
(
    id          BIGINT PRIMARY KEY DEFAULT nextval('v1.user_photos_seq'::regclass),
    user_id     BIGINT                   NOT NULL,
    dir         VARCHAR(64)              NOT NULL,
    extension   VARCHAR(10),
    photo_hash  VARCHAR(64)              NOT NULL UNIQUE,
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL,
    is_avatar   BOOLEAN                  NOT NULL,
    description VARCHAR(50)
);

ALTER TABLE v1.user_photos
    ADD CONSTRAINT FK_USER_PHOTOS_TO_USER FOREIGN KEY (user_id) REFERENCES v1.users (id) ON DELETE CASCADE;

ALTER TABLE v1.user_photos
    ADD CONSTRAINT uq_user_photos_user_dir UNIQUE (user_id, dir);

CREATE INDEX idx_user_photos_photo_hash ON v1.user_photos (photo_hash);

/*--------------------------------------------------------------------------------------------------------------------*/