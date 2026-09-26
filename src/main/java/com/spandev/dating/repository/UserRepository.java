package com.spandev.dating.repository;

import com.spandev.dating.entity.User;
import com.spandev.dating.enums.AccessType;
import com.spandev.dating.enums.DeletionReason;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailHash(String emailHash);

    Optional<User> findTopByOrderByIdDesc();

    @EntityGraph(attributePaths = {"userPhotos"})
    Optional<User> findByUuidId(UUID uuid);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.secondaryCities WHERE u.id = :id")
    Optional<User> findByIdWithSecondaryCities(@Param("id") Long id);

    @Query("SELECT u FROM User u WHERE u.uuidId IN :userUuids")
    List<User> findByUuidIdIn(@Param("userUuids") Set<UUID> userUuids);

    List<User> findAllByUuidIdIn(List<UUID> userUuids);

    @Query("SELECT u " +
            "FROM User u " +
            "WHERE u.anonymizedAt IS NULL " +
            "AND u.deletionReason IS NOT NULL " +
            "AND u.deletionReason <> :delReason " +
            "AND u.deletedAt < :delPoint")
    List<User> findAllToAnonymize(
            @Param("delPoint") Instant delPoint,
            @Param("delReason") DeletionReason delReason);

    boolean existsByAccessType(AccessType accessType);

    @Query("SELECT u.verified FROM User u WHERE u.uuidId = :uuidId")
    Boolean findByIdVerified(@Param("uuidId") UUID uuidId);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.deletedBy WHERE u.uuidId = :uuidId")
    Optional<User> findByUuidWithDeletedBy(@Param("uuidId") UUID uuidId);

    @Query("SELECT u " +
            "FROM User u " +
            "WHERE u.accessType = :accessType " +
            "AND u.anonymizedAt IS NULL " +
            "AND u.deletedAt IS NULL " +
            "AND u.deletionReason IS NULL " +
            "AND u.lastActive < :timePoint")
    List<User> findAllNotActive(
            @Param("timePoint") long timePoint,
            @Param("accessType") AccessType accessType);

    // для тестовой версии просто Integer
    // 1 - approved, 2 - pending, 3 - rejected
    @Query("SELECT COUNT(u.id) FROM User u WHERE u.photoVerificationStatus = 2")
    int countPendingVerificationPhotosCnt();

    /**
     * Берёт пессимистичную блокировку на пользователя.
     * Используется для атомарной проверки лимита избранного.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);
}
