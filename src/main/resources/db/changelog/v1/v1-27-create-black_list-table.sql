/*--------------------------------------------------------------------------------------------------------------------*/
/*  black_list */

CREATE SEQUENCE v1.black_list_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.black_list
(
    id             BIGINT PRIMARY KEY                DEFAULT nextval('v1.black_list_seq'),
    init_user_id   BIGINT                   NOT NULL,
    target_user_id BIGINT                   NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT bl_init_user_fk FOREIGN KEY (init_user_id) REFERENCES v1.users (id),
    CONSTRAINT bl_target_user_fk FOREIGN KEY (target_user_id) REFERENCES v1.users (id),
    CONSTRAINT bl_unique UNIQUE (init_user_id, target_user_id)
);

/*--------------------------------------------------------------------------------------------------------------------*/