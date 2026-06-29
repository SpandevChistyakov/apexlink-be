package com.spandev.dating.repository;

import com.spandev.dating.entity.Moderation;
import com.spandev.dating.enums.UserField;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ModerationRepository extends JpaRepository<Moderation, Long> {

    Optional<Moderation> findByUserIdAndFieldName(Long userId, UserField fieldName);

    Optional<Moderation> findByUserUuidIdAndFieldName(UUID uuid, UserField fieldName);

    List<Moderation> findAllByUserUuidId(UUID uuidId);

    int countByFinalStatusAndLockedByIsNull(FinalModerationStatus status);

    @Query(value = """
            SELECT * FROM v1.moderation m
            -- final_status = 2 = PENDING (см. enums.moderation.FinalModerationStatus.java)
            WHERE m.final_status = 2
              AND m.human_verdict IS NULL
              AND m.locked_by IS NULL
            ORDER BY m.created_at ASC
            LIMIT 1
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<Moderation> findNextForModeration();

    @EntityGraph(attributePaths = {"user"})
    @Query("SELECT m FROM Moderation m WHERE m.id = :id")
    Optional<Moderation> findByIdWithUser(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Moderation m SET m.lockedBy = NULL, m.lockedAt = NULL " +
            "WHERE m.lockedAt IS NOT NULL AND m.lockedAt < :lockExpiryTime")
    int unlockExpired(@Param("lockExpiryTime") Instant lockExpiryTime);

    void deleteByUserIdAndFieldName(Long userId, UserField field);
}
