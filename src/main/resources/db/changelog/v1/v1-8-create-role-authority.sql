/*--------------------------------------------------------------------------------------------------------------------*/
/*  role_authority */

DROP TABLE IF EXISTS v1.role_authority CASCADE;

CREATE TABLE v1.role_authority
(
    role_id      BIGINT NOT NULL,
    authority_id BIGINT NOT NULL,
    CONSTRAINT unique_role_authority UNIQUE (role_id, authority_id)
);

ALTER TABLE v1.role_authority
    ADD CONSTRAINT ROLE_FK_16 FOREIGN KEY (role_id) REFERENCES v1.roles (id);
ALTER TABLE v1.role_authority
    ADD CONSTRAINT AUTHORITY_FK_16 FOREIGN KEY (authority_id) REFERENCES v1.authorities (id);

/*--------------------------------------------------------------------------------------------------------------------*/
