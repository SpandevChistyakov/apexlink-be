/*--------------------------------------------------------------------------------------------------------------------*/
/*  user_photos */

DROP SEQUENCE IF EXISTS v1.USER_PHOTOS_SEQ CASCADE;
DROP TABLE IF EXISTS v1.user_photos CASCADE;

CREATE SEQUENCE v1.USER_PHOTOS_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.user_photos
(
id BIGINT PRIMARY KEY DEFAULT nextval('v1.USER_PHOTOS_SEQ'::regclass),
user_id BIGINT NOT NULL,
file_key VARCHAR(64) NOT NULL,
uploaded_at TIMESTAMP NOT NULL,
is_avatar BOOLEAN NOT NULL
);

ALTER TABLE v1.user_photos
ADD CONSTRAINT FK_PHOTO_TO_USER FOREIGN KEY (user_id) REFERENCES v1.users (id);

/*--------------------------------------------------------------------------------------------------------------------*/