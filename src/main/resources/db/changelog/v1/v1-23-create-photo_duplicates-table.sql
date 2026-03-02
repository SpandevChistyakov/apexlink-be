/*--------------------------------------------------------------------------------------------------------------------*/
/*  photo_duplicates - таблица для отслеживания дубликатов фото
    owner_user:  владелец оригинального фото (NULL если пользователь удален)
    loader_user: пользователь, загружающий дубликат (NULL если пользователь удален)
    user_photo:  ссылка на фото в user_photos (удаляется каскадно)
    photo_hash:  хеш фото
----------------------------------------------------------------------------------------------------------------------*/

DROP SEQUENCE IF EXISTS v1.photo_duplicates_seq CASCADE;
DROP TABLE IF EXISTS v1.photo_duplicates CASCADE;

CREATE SEQUENCE v1.photo_duplicates_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.photo_duplicates
(
    id          BIGINT PRIMARY KEY DEFAULT nextval('v1.photo_duplicates_seq'::regclass),
    owner_user  BIGINT,                   -- NULL если пользователь удален
    loader_user BIGINT,                   -- NULL если пользователь удален
    user_photo  BIGINT                   NOT NULL,
    photo_hash  VARCHAR(64)              NOT NULL,
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL
);

-- Внешние ключи
ALTER TABLE v1.photo_duplicates
    ADD CONSTRAINT ph_dpl_to_owner_user_fk FOREIGN KEY (owner_user) REFERENCES v1.users (id) ON DELETE SET NULL;
ALTER TABLE v1.photo_duplicates
    ADD CONSTRAINT ph_dpl_to_loader_user_fk FOREIGN KEY (loader_user) REFERENCES v1.users (id) ON DELETE SET NULL;
ALTER TABLE v1.photo_duplicates
    ADD CONSTRAINT ph_dpl_to_photo_hash_fk FOREIGN KEY (user_photo) REFERENCES v1.user_photos (id) ON DELETE CASCADE;

-- Индексы для производительности
CREATE INDEX idx_photo_duplicates_hash ON v1.photo_duplicates (photo_hash);

/*--------------------------------------------------------------------------------------------------------------------*/
