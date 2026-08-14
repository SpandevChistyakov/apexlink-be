package com.spandev.dating.repository;

import com.spandev.dating.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    @Query("SELECT f " +
            "FROM Favorite f " +
            "WHERE f.user.uuidId = :uuidId " +
            "AND f.targetUser.uuidId = :targetUuid")
    Optional<Favorite> findByUserUuidAndTargetUserUuid(@Param("uuidId") UUID uuidId, @Param("targetUuid") UUID targetUuid);

    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END " +
            "FROM Favorite f " +
            "WHERE f.user.uuidId = :uuidId " +
            "AND f.targetUser.uuidId = :targetUuid")
    boolean isUserInFavorites(@Param("uuidId") UUID uuidId, @Param("targetUuid") UUID targetUuid);

    @Query("SELECT COUNT(f.id) " +
            "FROM Favorite f " +
            "WHERE f.targetUser.deletedAt IS NULL " +
            "AND f.user.uuidId = :uuidId")
    int countByUserUuidId(@Param("uuidId") UUID uuidId);

    boolean existsByUserUuidIdAndTargetUserUuidId(UUID userUuid, UUID targetUuid);

    void deleteByUserUuidIdAndTargetUserUuidId(UUID uuidId, UUID targetUserUuid);

    @Query("SELECT f.targetUser.uuidId " +
            "FROM Favorite f " +
            "WHERE f.targetUser.deletedAt IS NULL " +
            "AND f.user.uuidId = :uuidId")
    List<UUID> findAllFavorites(@Param("uuidId") UUID uuidId);

    @Query("SELECT f " +
            "FROM Favorite f JOIN FETCH f.targetUser " +
            "WHERE f.targetUser.deletedAt IS NULL " +
            "AND f.user.uuidId = :uuidId")
    List<Favorite> findByUserUuidId(@Param("uuidId") UUID uuidId);
}


