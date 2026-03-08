/*--------------------------------------------------------------------------------------------------------------------*/
/*  profile_view */

DROP SEQUENCE IF EXISTS v1.profile_view_seq CASCADE;
DROP TABLE IF EXISTS v1.profile_view CASCADE;

CREATE SEQUENCE v1.profile_view_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.profile_view
(
    id        BIGINT PRIMARY KEY DEFAULT nextval('v1.profile_view_seq'::regclass),
    viewer    BIGINT      NOT NULL,
    viewed    BIGINT      NOT NULL,
    viewed_at TIMESTAMPTZ NOT NULL,
    checked   BOOLEAN     NOT NULL
);

ALTER TABLE v1.profile_view
    ADD CONSTRAINT profile_view_to_viewer_fk FOREIGN KEY (viewer) REFERENCES v1.users (id) ON DELETE CASCADE;
ALTER TABLE v1.profile_view
    ADD CONSTRAINT profile_view_to_viewed_fk FOREIGN KEY (viewed) REFERENCES v1.users (id) ON DELETE CASCADE;
ALTER TABLE v1.profile_view
    ADD CONSTRAINT profile_view_viewer_viewed_unique UNIQUE (viewer, viewed);

CREATE INDEX idx_profile_view_viewer ON v1.profile_view (viewer);
CREATE INDEX idx_profile_view_viewed ON v1.profile_view (viewed);

/*--------------------------------------------------------------------------------------------------------------------*/
