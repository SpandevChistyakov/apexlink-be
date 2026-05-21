package com.spandev.dating.repository;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.VideoAnswer;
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

public interface VideoAnswerRepository extends JpaRepository<VideoAnswer, Long> {

    Optional<VideoAnswer> findByVideoHash(String hash);

    @Query("SELECT v FROM VideoAnswer v WHERE v.user.uuidId = :userUuid")
    List<VideoAnswer> findByUserUuid(@Param("userUuid") UUID userUuid);

    Optional<VideoAnswer> findByUserAndFileName(User user, String fileName);

    @Modifying
    @Query("DELETE FROM VideoAnswer v WHERE v.user.id IN :userIds")
    void deleteAllByUserIn(@Param("userIds") List<Long> userIds);

    int countByFinalStatusAndLockedByIsNull(FinalModerationStatus finalModerationStatus);

    @Query(value = """
            SELECT * FROM v1.video_answer v
            -- final_status = 2 = PENDING (см. enums.moderation.FinalModerationStatus.java)
            WHERE v.final_status = 2
              AND v.human_verdict IS NULL
              AND v.locked_by IS NULL
            ORDER BY v.created_at ASC
            LIMIT 1
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<VideoAnswer> findNextForModeration();

    @EntityGraph(attributePaths = "user")
    @Query("SELECT v FROM VideoAnswer v WHERE v.id = :moderationId")
    Optional<VideoAnswer> findByIdWithUser(@Param("moderationId") Long moderationId);

    @Modifying
    @Query("UPDATE VideoAnswer v SET v.lockedBy = NULL, v.lockedAt = NULL " +
            "WHERE v.lockedAt IS NOT NULL AND v.lockedAt < :lockExpiryTime")
    int unlockExpired(@Param("lockExpiryTime") Instant lockExpiryTime);
}
