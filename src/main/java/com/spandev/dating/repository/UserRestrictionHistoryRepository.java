package com.spandev.dating.repository;

import com.spandev.dating.entity.UserRestrictionHistory;
import com.spandev.dating.enums.moderation.RestrictionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRestrictionHistoryRepository extends JpaRepository<UserRestrictionHistory, Long> {

    @Query("SELECT h " +
            "FROM UserRestrictionHistory h " +
            "WHERE h.endedAt IS NULL " +
            "AND h.user.id = :userId")
    List<UserRestrictionHistory> findAllActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT h " +
            "FROM UserRestrictionHistory h " +
            "JOIN FETCH h.user u " +
            "WHERE h.endedAt IS NULL " +
            "AND u.uuidId = :uuid")
    List<UserRestrictionHistory> findAllActiveByUserUuid(@Param("uuid") UUID uuid);

    @Query("SELECT h " +
            "FROM UserRestrictionHistory h " +
            "WHERE h.endedAt IS NULL " +
            "AND h.user.id = :userId " +
            "AND h.restrictionType = :type")
    Optional<UserRestrictionHistory> findActiveByUserIdAndRestrictionType(
            @Param("userId") Long userId,
            @Param("type") RestrictionType type
    );

    @Query("SELECT u " +
            "FROM UserRestrictionHistory u " +
            "JOIN FETCH u.user " +
            "WHERE u.restrictionType IN :temporaryTypes " +
            "AND u.endedAt IS NULL")
    List<UserRestrictionHistory> findAllBanedWithUsers(@Param("temporaryTypes") List<RestrictionType> temporaryTypes);
}

