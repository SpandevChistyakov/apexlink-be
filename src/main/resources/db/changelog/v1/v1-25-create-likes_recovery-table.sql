/*--------------------------------------------------------------------------------------------------------------------
    TABLE: redis_template_recovery
    DESC:  Хранит записи, которые нужно "догнать" в redisTemplate после восстановления

    FIELDS:
        id              - PK, уникальный ID
        ops_for         - тип данных - opsForSet, opsForValue, opsForHash
        operation       - тип операции - add, remove, etc
        cache_key       - ключ в редис
        cache_value     - значение
----------------------------------------------------------------------------------------------------------------------*/

DROP SEQUENCE IF EXISTS v1.redis_template_recovery_seq CASCADE;
DROP TABLE IF EXISTS v1.redis_template_recovery CASCADE;

CREATE SEQUENCE v1.redis_template_recovery_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.redis_template_recovery
(
    id          BIGINT PRIMARY KEY DEFAULT nextval('v1.redis_template_recovery_seq'::regclass),
    ops_for     VARCHAR(10)   NOT NULL,
    operation   VARCHAR(10)   NOT NULL,
    cache_key   VARCHAR(128)  NOT NULL,
    cache_value VARCHAR(1024) NOT NULL
);

/*--------------------------------------------------------------------------------------------------------------------*/

/*--------------------------------------------------------------------------------------------------------------------
TABLE: cacheable_recovery
DESC:  Хранит записи, которые нужно инвалидировать в @Cacheable после восстановления redis

FIELDS:
    id              - PK, уникальный ID
    cache_name      - имя кэша
    cache_key       - ключ в редис
----------------------------------------------------------------------------------------------------------------------*/

DROP SEQUENCE IF EXISTS v1.cacheable_recovery_seq CASCADE;
DROP TABLE IF EXISTS v1.cacheable_recovery CASCADE;

CREATE SEQUENCE v1.cacheable_recovery_seq AS BIGINT START WITH 1 INCREMENT BY 1;

CREATE TABLE v1.cacheable_recovery
(
    id         BIGINT PRIMARY KEY DEFAULT nextval('v1.cacheable_recovery_seq'::regclass),
    cache_name VARCHAR(128)  NOT NULL,
    cache_key  VARCHAR(1024) NOT NULL
);

/*--------------------------------------------------------------------------------------------------------------------*/

/*--------------------------------------------------------------------------------------------------------------------
    TABLE: cache_recovery_status
    DESC:  Флаг состояния восстановления redis
----------------------------------------------------------------------------------------------------------------------*/

DROP TABLE IF EXISTS v1.cache_recovery_status CASCADE;

CREATE TABLE v1.cache_recovery_status
(
    in_progress BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at  TIMESTAMP DEFAULT NOW()
);

INSERT INTO v1.cache_recovery_status (in_progress) VALUES (FALSE);

/*--------------------------------------------------------------------------------------------------------------------*/
