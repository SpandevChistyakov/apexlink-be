/*--------------------------------------------------------------------------------------------------------------------*/
/*  user_role */

DROP TABLE IF EXISTS v1.user_role CASCADE;

CREATE TABLE v1.user_role
(
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    CONSTRAINT unique_user_role UNIQUE (user_id, role_id)
);


ALTER TABLE v1.user_role
    ADD CONSTRAINT USER_FK_15 FOREIGN KEY (user_id) REFERENCES v1.users (id);
ALTER TABLE v1.user_role
    ADD CONSTRAINT ROLE_FK_15 FOREIGN KEY (role_id) REFERENCES v1.roles (id);

/*--------------------------------------------------------------------------------------------------------------------*/
