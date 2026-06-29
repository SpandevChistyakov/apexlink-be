package com.spandev.dating.repository;

import com.spandev.dating.entity.PhotoDescriptionModeration;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PhotoDescriptionModerationRepository extends JpaRepository<PhotoDescriptionModeration, Long> {

    Optional<PhotoDescriptionModeration> findByUserPhotoId(Long userPhotoId);

    void deleteByUserPhotoId(Long userPhotoId);

    int countByFinalStatusAndLockedByIsNull(FinalModerationStatus finalModerationStatus);

    @Query(value = """
            SELECT * FROM v1.photo_description_moderation m
            -- final_status = 2 = PENDING (см. enums.moderation.FinalModerationStatus.java)
            WHERE m.final_status = 2
              AND m.human_verdict IS NULL
              AND m.locked_by IS NULL
            ORDER BY m.created_at ASC
            LIMIT 1
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<PhotoDescriptionModeration> findNextForModeration();

    @EntityGraph(attributePaths = "userPhoto")
    @Query("SELECT m FROM PhotoDescriptionModeration m WHERE m.id = :id")
    Optional<PhotoDescriptionModeration> findByIdWithUserPhoto(@Param("id") Long id);

    @EntityGraph(attributePaths = {"userPhoto", "userPhoto.user"})
    @Query("SELECT m FROM PhotoDescriptionModeration m WHERE m.id = :id")
    Optional<PhotoDescriptionModeration> findByIdWithUserPhotoAndUser(@Param("id") Long id);

    @EntityGraph(attributePaths = {"userPhoto", "userPhoto.user"})
    @Query("SELECT m FROM PhotoDescriptionModeration m WHERE m.userPhoto.id = :photoId")
    Optional<PhotoDescriptionModeration> findByPhotoIdWithUserPhotoAndUser(@Param("photoId") Long photoId);

    @EntityGraph(attributePaths = "userPhoto")
    List<PhotoDescriptionModeration> findByUserPhotoIdIn(List<Long> photoIds);

    @Modifying
    @Query("UPDATE PhotoDescriptionModeration m SET m.lockedBy = NULL, m.lockedAt = NULL " +
            "WHERE m.lockedAt IS NOT NULL AND m.lockedAt < :lockExpiryTime")
    int unlockExpired(@Param("lockExpiryTime") Instant lockExpiryTime);
}
