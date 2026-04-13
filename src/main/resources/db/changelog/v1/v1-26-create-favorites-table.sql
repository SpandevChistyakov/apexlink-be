/*--------------------------------------------------------------------------------------------------------------------*/
/*  favorites */

DROP SEQUENCE IF EXISTS v1.favorites_seq CASCADE;
DROP TABLE IF EXISTS v1.favorites CASCADE;

CREATE SEQUENCE v1.favorites_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.favorites
(
    id         BIGINT PRIMARY KEY DEFAULT nextval('v1.favorites_seq'::regclass),
    user_id    BIGINT                   NOT NULL,
    target_id  BIGINT                   NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

ALTER TABLE v1.favorites
    ADD CONSTRAINT favorites_to_user_id FOREIGN KEY (user_id) REFERENCES v1.users (id) ON DELETE CASCADE;
ALTER TABLE v1.favorites
    ADD CONSTRAINT favorites_to_target_id FOREIGN KEY (target_id) REFERENCES v1.users (id) ON DELETE CASCADE;

CREATE INDEX idx_favorites_to_user ON v1.favorites (user_id);

ALTER TABLE v1.favorites
    ADD CONSTRAINT uk_user_id_target_id UNIQUE (user_id, target_id);

/*--------------------------------------------------------------------------------------------------------------------*/