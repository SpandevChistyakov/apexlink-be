package com.spandev.dating.repository;

import com.spandev.dating.entity.EmailRegistry;
import com.spandev.dating.enums.EmailHolderType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface EmailRegistryRepository extends JpaRepository<EmailRegistry, Long> {

    /**
     * Атомарно пытается занять email_hash в реестре.
     * Если email уже занят — возвращает Optional.empty(), исключения не бросает.
     */
    @Query(value = """
            INSERT INTO v1.email_registry (email_hash, holder_type, holder_id, expires_at)
            VALUES (:emailHash, :holderType, :holderId, :expiresAt)
            ON CONFLICT (email_hash) DO NOTHING
            RETURNING id
            """, nativeQuery = true)
    Optional<Long> tryAcquire(
            @Param("emailHash") String emailHash,
            @Param("holderType") int holderType,
            @Param("holderId") Long holderId,
            @Param("expiresAt") Instant expiresAt
    );

    /**
     * Обновляет holder_id после того, как сущность-владелец сохранена
     * и получила свой id.
     */
    @Modifying
    @Query(value = """
            UPDATE v1.email_registry
            SET holder_id = :holderId
            WHERE email_hash = :emailHash AND holder_type = :holderType
            """, nativeQuery = true)
    int updateHolderId(
            @Param("emailHash") String emailHash,
            @Param("holderType") int holderType,
            @Param("holderId") Long holderId
    );

    /**
     * Атомарно «переводит» email из RESERVED/CHANGE_REQUEST в USER.
     * Возвращает 1, если получилось; 0, если записи не было.
     */
    @Modifying
    @Query(value = """
            UPDATE v1.email_registry
            SET holder_type = 1, holder_id = :userId, expires_at = NULL
            WHERE email_hash = :emailHash AND holder_type != 1
            """, nativeQuery = true)
    int transferToUser(
            @Param("emailHash") String emailHash,
            @Param("userId") Long userId
    );

    /**
     * Освобождает email (при откате транзакции, при отмене change-request).
     */
    @Modifying
    @Query(value = """
            DELETE FROM v1.email_registry
            WHERE email_hash = :emailHash AND holder_type = :holderType
            """, nativeQuery = true)
    int release(
            @Param("emailHash") String emailHash,
            @Param("holderType") int holderType
    );

    @Query("SELECT r FROM EmailRegistry r " +
            "WHERE r.emailHash = :emailHash " +
            "AND r.holderType = :holderType " +
            "AND r.holderId = :holderId")
    Optional<EmailRegistry> findByEmailHashAndHolderTypeAndHolderId(
            @Param("emailHash") String emailHash,
            @Param("holderType") EmailHolderType holderType,
            @Param("holderId") long holderId
    );

    /**
     * Проверка: занят ли email (для быстрых ответов и для change-request).
     */
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM EmailRegistry e WHERE e.emailHash = :emailHash")
    boolean existsByEmailHash(@Param("emailHash") String emailHash);

    /**
     * Фоновый джоб: чистка просроченных записей.
     */
    @Modifying
    @Query("DELETE FROM EmailRegistry e WHERE e.expiresAt IS NOT NULL AND e.expiresAt < :now")
    int deleteExpired(@Param("now") Instant now);

    @Modifying
    @Query("DELETE FROM EmailRegistry e WHERE e.emailHash = :emailHash AND e.holderType = :holderType")
    void deleteByEmailHashAndHolderType(
            @Param("emailHash") String emailHash,
            @Param("holderType") EmailHolderType holderType);
}