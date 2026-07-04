package com.spandev.dating.repository;

import com.spandev.dating.entity.UserRestrictionHistory;
import com.spandev.dating.enums.moderation.RestrictionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRestrictionHistoryRepository extends JpaRepository<UserRestrictionHistory, Long> {

    @Query("SELECT h " +
            "FROM UserRestrictionHistory h " +
            "WHERE h.endedAt IS NULL " +
            "AND h.user.id = :userId")
    List<UserRestrictionHistory> findAllActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT h " +
            "FROM UserRestrictionHistory h " +
            "WHERE h.endedAt IS NULL " +
            "AND h.user.id = :userId " +
            "AND h.restrictionType = :type")
    Optional<UserRestrictionHistory> findActiveByUserIdAndRestrictionType(
            @Param("userId") Long userId,
            @Param("type") RestrictionType type
    );
}

