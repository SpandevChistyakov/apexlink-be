/*--------------------------------------------------------------------------------------------------------------------*/
/*  user_city */

DROP TABLE IF EXISTS v1.user_city CASCADE;

CREATE TABLE v1.user_city
(
    user_id BIGINT NOT NULL,
    city_id BIGINT NOT NULL,
    CONSTRAINT unique_user_city UNIQUE (user_id, city_id)
);

ALTER TABLE v1.user_city
    ADD CONSTRAINT USER_FK_16 FOREIGN KEY (user_id) REFERENCES v1.users (id);
ALTER TABLE v1.user_city
    ADD CONSTRAINT CITY_FK_16 FOREIGN KEY (city_id) REFERENCES v1.cities (id);

/*--------------------------------------------------------------------------------------------------------------------*/
