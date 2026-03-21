/*--------------------------------------------------------------------------------------------------------------------
    TABLE: mutual_likes
    DESC:  Хранит взаимные лайки (мэтчи) между пользователями

    FIELDS:
        id              - PK, уникальный ID мэтча
        first_user      - ID первого пользователя (FK, on delete cascade)
        second_user     - ID второго пользователя (FK, on delete cascade)
        matched_at      - Timestamp создания мэтча
        first_checked   - Флаг просмотра для first_user
        second_checked  - Флаг просмотра для second_user

    CONSTRAINTS:
        unique_mutual_pair          - Уникальность пары (first, second)
        check_first_less_than_second - first_user всегда меньше second_user

    INDEXES:
        idx_mutual_likes_first   - Поиск по first_user
        idx_mutual_likes_second  - Поиск по second_user
        idx_mutual_likes_matched - Сортировка по дате

    NOTES:
        - Всегда храним пары с first_user < second_user
        - Флаги checked = false для новых мэтчей
        - При поиске мэтчей пользователя проверяем оба поля (OR)
----------------------------------------------------------------------------------------------------------------------*/

DROP SEQUENCE IF EXISTS v1.mutual_likes_seq CASCADE;
DROP TABLE IF EXISTS v1.mutual_likes CASCADE;

CREATE SEQUENCE v1.mutual_likes_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.mutual_likes
(
    id             BIGINT PRIMARY KEY DEFAULT nextval('v1.mutual_likes_seq'::regclass),
    first_user     BIGINT                   NOT NULL,
    second_user    BIGINT                   NOT NULL,
    matched_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    first_checked  BOOLEAN                  NOT NULL,
    second_checked BOOLEAN                  NOT NULL
);

-- Внешние ключи
ALTER TABLE v1.mutual_likes
    ADD CONSTRAINT first_user_to_user_fk FOREIGN KEY (first_user) REFERENCES v1.users (id) ON DELETE CASCADE;
ALTER TABLE v1.mutual_likes
    ADD CONSTRAINT second_user_to_user_fk FOREIGN KEY (second_user) REFERENCES v1.users (id) ON DELETE CASCADE;

-- Уникальность
ALTER TABLE v1.mutual_likes
    ADD CONSTRAINT unique_mutual_pair UNIQUE (first_user, second_user);

-- Проверка порядка
ALTER TABLE v1.mutual_likes
    ADD CONSTRAINT check_first_less_than_second CHECK (first_user < second_user);

-- Индексы
CREATE INDEX idx_mutual_likes_first ON v1.mutual_likes (first_user);
CREATE INDEX idx_mutual_likes_second ON v1.mutual_likes (second_user);
CREATE INDEX idx_mutual_likes_matched ON v1.mutual_likes (matched_at);

/*--------------------------------------------------------------------------------------------------------------------*/
