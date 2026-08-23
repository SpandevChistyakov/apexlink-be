/*--------------------------------------------------------------------------------------------------------------------*/
/*  tickets */

CREATE SEQUENCE v1.ticket_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.tickets
(
    id                    BIGINT PRIMARY KEY                       DEFAULT nextval('v1.ticket_seq'),
    uuid_id               UUID                     NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    ticket_type           INTEGER                  NOT NULL, -- 1(COMPLAINT), 2(SUPPORT)
    created_by            BIGINT                   NOT NULL,
    created_at            TIMESTAMP WITH TIME ZONE NOT NULL        DEFAULT NOW(),
    ticket_status         INTEGER                  NOT NULL, -- 1(OPEN), 2(IN_PROGRESS), 3(PROCESSING), 4(WAITING_FOR_USER), 5(CLOSED)
    category              INTEGER                  NOT NULL,
    assigned_to           BIGINT,
    locked_at             TIMESTAMP WITH TIME ZONE,
    locked_by             BIGINT,
    reported_user         BIGINT,
    reported_content_type INTEGER,                           -- '1 - PHOTO', '2 - PROFILE' или '3 - MESSAGE'
    reported_content_id   BIGINT,
    content               VARCHAR(2000),                     -- NOT NULL в случае жалобы на сообщение
    closed_at             TIMESTAMP WITH TIME ZONE,
    updated_at            TIMESTAMP WITH TIME ZONE NOT NULL        DEFAULT NOW(),

    CONSTRAINT ticket_created_by_fk FOREIGN KEY (created_by) REFERENCES v1.users (id),
    CONSTRAINT ticket_assigned_to_fk FOREIGN KEY (assigned_to) REFERENCES v1.users (id),
    CONSTRAINT ticket_locked_by_fk FOREIGN KEY (locked_by) REFERENCES v1.users (id),
    CONSTRAINT ticket_reported_user_fk FOREIGN KEY (reported_user) REFERENCES v1.users (id)
);

CREATE INDEX idx_ticket_type ON v1.tickets (ticket_type);
CREATE INDEX idx_ticket_created_by ON v1.tickets (created_by);
CREATE INDEX idx_ticket_created_at ON v1.tickets (created_at DESC);
CREATE INDEX idx_ticket_reported_user ON v1.tickets (reported_user);
CREATE INDEX idx_ticket_status_type ON v1.tickets (ticket_status, ticket_type);
CREATE INDEX idx_ticket_uuid_id ON v1.tickets (uuid_id);

-- Ограничение для жалобы vs поддержки
ALTER TABLE v1.tickets
    ADD CONSTRAINT ticket_reporting_check
        CHECK (
            ((ticket_type = 1 AND reported_user IS NOT NULL AND reported_content_type IS NOT NULL)
                OR
             (ticket_type = 2 AND reported_user IS NULL AND reported_content_type IS NULL))
                AND
            (reported_content_type = 3 OR content IS NULL)
            );

-- Ограничение для жалобы vs поддержки
ALTER TABLE v1.tickets
    ADD CONSTRAINT closed_at_required
        CHECK (ticket_status <> 5 OR closed_at IS NOT NULL);

COMMENT
ON COLUMN v1.tickets.ticket_type IS '1=complaint, 2=support';
COMMENT
ON COLUMN v1.tickets.ticket_status IS '1=open, 2=in_progress, 3=processing, 4=waiting_for_user, 5=closed';
COMMENT
ON COLUMN v1.tickets.reported_content_type IS '1=PHOTO, 2=PROFILE, 3=MESSAGE';

/*--------------------------------------------------------------------------------------------------------------------*/
/*  ticket_message */

CREATE SEQUENCE v1.ticket_message_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.ticket_message
(
    id         BIGINT PRIMARY KEY                DEFAULT nextval('v1.ticket_message_seq'),
    ticket_id  BIGINT                   NOT NULL,
    sender_id  BIGINT                   NOT NULL,
    message    VARCHAR(1000)            NOT NULL,
    checked    BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT ticket_message_ticket_fk FOREIGN KEY (ticket_id) REFERENCES v1.tickets (id),
    CONSTRAINT ticket_message_sender_fk FOREIGN KEY (sender_id) REFERENCES v1.users (id)
);

CREATE INDEX idx_ticket_message_ticket ON v1.ticket_message (ticket_id);

/*--------------------------------------------------------------------------------------------------------------------*/
/*  ticket_attachment */

CREATE SEQUENCE v1.ticket_attachment_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.ticket_attachment
(
    id         BIGINT PRIMARY KEY                DEFAULT nextval('v1.ticket_attachment_seq'),
    ticket_id  BIGINT                   NOT NULL,
    file_name  VARCHAR(256)             NOT NULL,
    file_path  VARCHAR(512)             NOT NULL,
    file_size  BIGINT                   NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT ticket_attachment_ticket_fk FOREIGN KEY (ticket_id) REFERENCES v1.tickets (id)
);

CREATE INDEX idx_ticket_attachment_ticket ON v1.ticket_attachment (ticket_id);

ALTER SEQUENCE v1.ticket_seq OWNED BY v1.tickets.id;
ALTER SEQUENCE v1.ticket_message_seq OWNED BY v1.ticket_message.id;
ALTER SEQUENCE v1.ticket_attachment_seq OWNED BY v1.ticket_attachment.id;

/*--------------------------------------------------------------------------------------------------------------------*/