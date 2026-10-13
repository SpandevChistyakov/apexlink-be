package com.spandev.dating.repository;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserPhotoRepository extends JpaRepository<UserPhoto, Long> {

    Optional<UserPhoto> findFirstByUser(User user);

    @Query("SELECT u FROM UserPhoto u " +
            "WHERE u.user.id = :userId " +
            "AND u.dir <> :avatar " +
            "AND u.finalStatus = :status " +
            "ORDER BY u.id LIMIT 1")
    Optional<UserPhoto> findFirstByUserAndFinalStatusNotMain(
            @Param("userId") Long userId,
            @Param("avatar") String avatar,
            @Param("status") FinalModerationStatus status);

    @Query("SELECT u FROM UserPhoto u " +
            "WHERE u.user.id = :userId " +
            "AND u.dir <> :avatar " +
            "AND u.finalStatus = :status " +
            "AND u.verified = TRUE " +
            "ORDER BY u.id LIMIT 1")
    Optional<UserPhoto> findFirstByUserAndFinalStatusAndVerifiedNotMain(
            @Param("userId") Long userId,
            @Param("avatar") String avatar,
            @Param("status") FinalModerationStatus status);

    @Query("SELECT EXISTS(" +
            "SELECT 1 FROM UserPhoto u " +
            "WHERE u.user.id = :userId " +
            "AND u.id <> :photoId " +
            "AND u.verified = TRUE " +
            "AND u.finalStatus = :status " +
            ")")
    boolean hasOtherVerifiedApprovedPhotos(
            @Param("userId") Long userId,
            @Param("photoId") Long photoId,
            @Param("status") FinalModerationStatus status);

    // для тестовой версии
    @Query("SELECT EXISTS(" +
            "SELECT 1 FROM UserPhoto u " +
            "WHERE u.user.id = :userId " +
            "AND u.id <> :photoId " +
            "AND u.finalStatus = :status " +
            ")")
    boolean hasOtherApprovedPhotos(
            @Param("userId") Long userId,
            @Param("photoId") Long photoId,
            @Param("status") FinalModerationStatus status);

    @Query("SELECT u FROM UserPhoto u " +
            "WHERE u.user.id = :userId " +
            "AND u.id <> :excludedId " +
            "AND u.finalStatus = :status " +
            "ORDER BY u.id LIMIT 1")
    Optional<UserPhoto> findFirstApprovedPhotoExcluding(
            @Param("userId") Long userId,
            @Param("excludedId") Long excludedId,
            @Param("status") FinalModerationStatus status);

    @Query("SELECT u FROM UserPhoto u " +
            "WHERE u.user.id = :userId " +
            "AND u.dir <> :avatar " +
            "ORDER BY u.id LIMIT 1")
    Optional<UserPhoto> findFirstByUserNotMain(
            @Param("userId") Long userId,
            @Param("avatar") String avatar);

    Optional<UserPhoto> findByUserAndDir(User currentUser, String dir);

    @Transactional(readOnly = true)
    @Query("SELECT u.userPhotos FROM User u WHERE u.id = :userId")
    List<UserPhoto> getUserPhotos(@Param("userId") Long userId);

    @Query("SELECT u FROM UserPhoto u WHERE u.user.id = :userId ORDER BY u.id")
    List<UserPhoto> getUserPhotosOrderedById(@Param("userId") Long userId);

    Optional<UserPhoto> findByUserAndId(User currentUser, Long photoId);

    Optional<UserPhoto> findByPhotoHash(String photoHash);

    @Query("SELECT u FROM UserPhoto u WHERE u.user.id = :userId AND u.isAvatar = true")
    Optional<UserPhoto> findMainPhotoByUserId(@Param("userId") Long userId);

    @Query("SELECT u FROM UserPhoto u WHERE u.user.uuidId = :uuid AND u.isAvatar = true")
    Optional<UserPhoto> findMainPhotoByUserUuid(@Param("uuid") UUID uuid);

    @Query("SELECT up FROM UserPhoto up JOIN FETCH up.user u " +
            "WHERE u.uuidId IN :uuids AND up.isAvatar = true AND up.finalStatus = :status")
    List<UserPhoto> findMainPhotosByUserIdsAndStatus(@Param("uuids") List<UUID> uuids, @Param("status") FinalModerationStatus status);

    @Query("SELECT u.user.id as userId, COUNT(u.id) as photoCnt " +
            "FROM UserPhoto u " +
            "WHERE u.finalStatus = :status " +
            "AND u.user.id IN :userIds " +
            "GROUP BY u.user.id")
    List<Object[]> getApprovedPhotoCountByUserBatch(
            @Param("userIds") List<Long> userIds,
            @Param("status") FinalModerationStatus status);

    @Modifying
    @Query("DELETE FROM UserPhoto up WHERE up.user.id IN :userIds")
    void deleteAllByUserIn(@Param("userIds") List<Long> userIds);

    @Query("SELECT COUNT(p.id) " +
            "FROM UserPhoto p " +
            "WHERE p.finalStatus = :finalStatus " +
            "AND p.lockedBy IS NULL " +
            "AND p.user.photoVerificationStatus = 1")
    int countByFinalStatusAndLockedByIsNull(
            @Param("finalStatus") FinalModerationStatus finalStatus
    );

    int countByUserIdAndFinalStatusAndIdNotIn(Long userId, FinalModerationStatus status, List<Long> photoIds);

    int countByUserIdAndFinalStatus(Long userId, FinalModerationStatus status);

    @Query(value = """
            SELECT p.* FROM v1.user_photos p
            JOIN v1.users u ON u.id = p.user_id
            -- final_status = 2 = PENDING (см. enums.moderation.FinalModerationStatus.java)
            WHERE p.final_status = 2
              AND p.human_verdict IS NULL
              AND p.locked_by IS NULL
              AND u.photo_verification_status = 1
            ORDER BY p.uploaded_at ASC
            LIMIT 1
            FOR UPDATE OF p SKIP LOCKED
            """, nativeQuery = true)
    Optional<UserPhoto> findNextForModeration();

    @EntityGraph(attributePaths = "user")
    @Query("SELECT u FROM UserPhoto u WHERE u.id = :moderationId")
    Optional<UserPhoto> findByIdWithUser(@Param("moderationId") Long moderationId);

    @Modifying
    @Query("UPDATE UserPhoto photo SET photo.lockedBy = NULL, photo.lockedAt = NULL " +
            "WHERE photo.lockedAt IS NOT NULL AND photo.lockedAt < :lockExpiryTime")
    int unlockExpired(@Param("lockExpiryTime") Instant lockExpiryTime);

    @Modifying
    @Query("UPDATE UserPhoto p SET p.isAvatar = false WHERE p.user.id = :userId AND p.isAvatar = true")
    void clearAvatarForUser(@Param("userId") Long userId);

    @Query(value = "SELECT COUNT(*) FROM v1.user_photos " +
            "WHERE user_id = :userId " +
            "AND status NOT IN (:statusIds)",
            nativeQuery = true)
    long countByUserIdAndStatusNotIn(
            @Param("userId") Long userId,
            @Param("statusIds") List<Integer> statusIds);
}
