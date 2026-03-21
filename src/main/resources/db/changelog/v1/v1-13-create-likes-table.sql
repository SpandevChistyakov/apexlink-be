/*--------------------------------------------------------------------------------------------------------------------*/
/*  likes */

DROP SEQUENCE IF EXISTS v1.likes_seq CASCADE;
DROP TABLE IF EXISTS v1.likes CASCADE;

CREATE SEQUENCE v1.likes_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.likes
(
    id         BIGINT PRIMARY KEY DEFAULT nextval('v1.likes_seq'::regclass),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    to_user    BIGINT                   NOT NULL,
    from_user  BIGINT                   NOT NULL,
    checked    BOOLEAN                  NOT NULL,
    mutual     BOOLEAN                  NOT NULL
);

ALTER TABLE v1.likes
    ADD CONSTRAINT likes_to_to_user FOREIGN KEY (to_user) REFERENCES v1.users (id) ON DELETE CASCADE;
ALTER TABLE v1.likes
    ADD CONSTRAINT likes_to_from_user FOREIGN KEY (from_user) REFERENCES v1.users (id) ON DELETE CASCADE;

CREATE INDEX idx_likes_to_user ON v1.likes (to_user);
CREATE INDEX idx_likes_from_user ON v1.likes (from_user);

ALTER TABLE v1.likes
    ADD CONSTRAINT uk_to_user_from_user UNIQUE (from_user, to_user);
ALTER TABLE v1.likes
    ADD CONSTRAINT check_user_not_self CHECK (to_user <> from_user);
CREATE INDEX idx_likes_created_at ON v1.likes (created_at);

/*--------------------------------------------------------------------------------------------------------------------*/