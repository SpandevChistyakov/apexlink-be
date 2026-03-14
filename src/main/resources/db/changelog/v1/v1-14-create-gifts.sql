/*--------------------------------------------------------------------------------------------------------------------*/
/*  gifts */

DROP SEQUENCE IF EXISTS v1.gifts_seq CASCADE;
DROP TABLE IF EXISTS v1.gifts CASCADE;

CREATE SEQUENCE v1.gifts_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.gifts
(
    id            BIGINT PRIMARY KEY                DEFAULT nextval('v1.gifts_seq'::regclass),
    to_user       BIGINT                   NOT NULL,
    from_user     BIGINT                   NOT NULL,
    gift_id       INTEGER                  NOT NULL,
    message       VARCHAR(128),
    private_gift  BOOLEAN                  NOT NULL DEFAULT FALSE,
    anonym        BOOLEAN                  NOT NULL DEFAULT FALSE,
    msg_seen      BOOLEAN                  NOT NULL DEFAULT FALSE,
    anonym_to_all BOOLEAN                  NOT NULL DEFAULT FALSE,
    gifted_at     TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS GIFT_TO_USER_IDX ON v1.gifts(to_user);

ALTER TABLE v1.gifts
    ADD CONSTRAINT GIFT_TO_USER_FK FOREIGN KEY (to_user) REFERENCES v1.users (id);
ALTER TABLE v1.gifts
    ADD CONSTRAINT GIFT_FROM_USER_FK FOREIGN KEY (from_user) REFERENCES v1.users (id);

/*--------------------------------------------------------------------------------------------------------------------*/