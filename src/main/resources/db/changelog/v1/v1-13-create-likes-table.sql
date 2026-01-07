/*--------------------------------------------------------------------------------------------------------------------*/
/*  likes */

DROP SEQUENCE IF EXISTS v1.LIKES_SEQ CASCADE;
DROP TABLE IF EXISTS v1.likes CASCADE;

CREATE SEQUENCE v1.LIKES_SEQ AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.likes
(
    id          BIGINT PRIMARY KEY DEFAULT nextval('v1.LIKES_SEQ'::regclass),
    user_init   BIGINT                   NOT NULL,
    user_target BIGINT                   NOT NULL,
    likes       BOOLEAN                  NOT NULL,
    photo_id    BIGINT                   NOT NULL,
    liked_at    TIMESTAMP WITH TIME ZONE NOT NULL
);

ALTER TABLE v1.likes
    ADD CONSTRAINT FK_USER_LIKES FOREIGN KEY (user_init) REFERENCES v1.users (id) ON DELETE CASCADE;

ALTER TABLE v1.likes
    ADD CONSTRAINT FK_USER_LIKED FOREIGN KEY (user_target) REFERENCES v1.users (id) ON DELETE CASCADE;

ALTER TABLE v1.likes
    ADD CONSTRAINT FK_LIKED_PHOTO FOREIGN KEY (photo_id) REFERENCES v1.user_photos (id) ON DELETE CASCADE;

/*--------------------------------------------------------------------------------------------------------------------*/