/*--------------------------------------------------------------------------------------------------------------------*/
/*  user_verification_photos */

DROP SEQUENCE IF EXISTS v1.user_verification_photos_seq CASCADE;
DROP TABLE IF EXISTS v1.user_verification_photos CASCADE;

CREATE SEQUENCE v1.user_verification_photos_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.user_verification_photos
(
    id          BIGINT PRIMARY KEY DEFAULT nextval('v1.user_verification_photos_seq'::regclass),
    user_id     BIGINT                   NOT NULL,
    dir         VARCHAR(64)              NOT NULL,
    extension   VARCHAR(10),
    photo_hash  VARCHAR(64)              NOT NULL UNIQUE,
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL
);

ALTER TABLE v1.user_verification_photos
    ADD CONSTRAINT fk_user_verification_photos_to_user FOREIGN KEY (user_id) REFERENCES v1.users (id);

/*--------------------------------------------------------------------------------------------------------------------*/