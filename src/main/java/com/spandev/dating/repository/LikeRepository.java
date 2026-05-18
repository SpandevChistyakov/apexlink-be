package com.spandev.dating.repository;

import com.spandev.dating.entity.Likes;
import com.spandev.dating.scheduler.dto.DeleteLikesDto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LikeRepository extends JpaRepository<Likes, Long> {

    boolean existsByFromUserUuidIdAndToUserUuidId(UUID fromUserId, UUID toUserId);

    @Query("SELECT l FROM Likes l JOIN FETCH l.fromUser fu JOIN FETCH l.toUser tu WHERE fu.uuidId = :fuUuid AND tu.uuidId = :tuUuid")
    Optional<Likes> findLikeWithUsersExtracted(@Param("fuUuid") UUID fromUserUuid, @Param("tuUuid") UUID toUserUuid);

    @Modifying
    @Query("UPDATE Likes l SET l.mutual = FALSE WHERE l.fromUser.uuidId = :fuUuid AND l.toUser.uuidId = :tuUuid")
    void setMutualFalse(@Param("fuUuid") UUID fromUserUuid, @Param("tuUuid") UUID toUserUuid);

    @Query("SELECT l.fromUser.uuidId, l.toUser.uuidId FROM Likes l WHERE l.createdAt < :delPoint AND l.mutual = FALSE")
    List<DeleteLikesDto> findLikesToDelete(@Param("delPoint") Instant delPoint);

    @Modifying
    @Query("DELETE FROM Likes l WHERE l.createdAt < :delPoint")
    int deleteOldLikes(@Param("delPoint") Instant delPoint);

    @Query("SELECT l FROM Likes l " +
            "JOIN FETCH l.fromUser fu " +
            "JOIN FETCH l.toUser tu " +
            "WHERE l.mutual = FALSE " +
            "AND (fu.uuidId IN :uuids OR tu.uuidId IN :uuids)")
    List<Likes> findAllByUserUuids(@Param("uuids") List<UUID> uuids);

    @Query("SELECT l FROM Likes l " +
            "JOIN FETCH l.fromUser fu " +
            "JOIN FETCH l.toUser tu " +
            "WHERE l.mutual = FALSE " +
            "AND (fu.uuidId = :uuidId OR tu.uuidId = :uuidId)")
    List<Likes> findAllByUserUuid(@Param("uuidId") UUID uuidId);

    @Query("SELECT COUNT(l) = 2 FROM Likes l WHERE l.fromUser.uuidId IN :uuids AND l.toUser.uuidId IN :uuids")
    boolean existsMutualLikeByUuids(@Param("uuids") List<UUID> uuids);

    @Query("SELECT COUNT(l) = 1 FROM Likes l WHERE l.fromUser.uuidId = :fromUserUuid AND l.toUser.uuidId = :toUserUuid")
    boolean existsIfILike(@Param("fromUserUuid") UUID fromUserUuid, @Param("toUserUuid") UUID toUserUuid);

    @Modifying
    @Query("UPDATE Likes l SET l.checked = TRUE WHERE l.toUser.id = :id")
    void setAllLikesCheckedByUser(@Param("id") Long id);

    @Query("SELECT l FROM Likes l JOIN FETCH l.fromUser fu WHERE l.toUser.id = :userId AND l.mutual = FALSE " +
            "AND fu.verified = TRUE AND l.id IN (" +
            "    SELECT MAX(l2.id) FROM Likes l2 WHERE l2.toUser.id = :userId GROUP BY l2.fromUser.id) " +
            "ORDER BY l.id DESC")
    List<Likes> findFirstPage(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT l FROM Likes l JOIN FETCH l.fromUser fu WHERE l.toUser.id = :userId AND l.mutual = FALSE " +
            "AND fu.verified = TRUE AND l.id < :cursor AND l.id IN (" +
            "    SELECT MAX(l2.id) FROM Likes l2 WHERE l2.toUser.id = :userId GROUP BY l2.fromUser.id) " +
            "ORDER BY l.id DESC")
    List<Likes> findNextPage(@Param("userId") Long userId, @Param("cursor") Long cursor, Pageable pageable);

    @Query("SELECT l FROM Likes l JOIN FETCH l.toUser tu WHERE l.fromUser.id = :userId " +
            "AND l.mutual = FALSE AND tu.verified = TRUE ORDER BY l.id DESC")
    List<Likes> findULikeFirstPage(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT l FROM Likes l JOIN FETCH l.toUser tu WHERE l.fromUser.id = :userId AND l.mutual = FALSE " +
            " AND tu.verified = TRUE AND l.id < :cursor ORDER BY l.id DESC")
    List<Likes> findULikeNextPage(@Param("userId") Long userId, @Param("cursor") Long cursor, Pageable pageable);

    @Query("SELECT l.toUser.uuidId FROM Likes l WHERE l.fromUser.uuidId = :uuidId")
    List<UUID> findAllUserUuids(@Param("uuidId") UUID uuidId);
}


