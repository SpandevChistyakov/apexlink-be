package com.spandev.dating.repository;

import com.spandev.dating.entity.MuteInterval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MuteIntervalRepository extends JpaRepository<MuteInterval, Long> {

    @Query("SELECT i " +
            "FROM MuteInterval i " +
            "WHERE i.user.uuidId = :userUuid " +
            "AND i.chatMate.uuidId = :chatMateUuid")
    Optional<MuteInterval> findByUuids(
            @Param("userUuid") UUID userUuid,
            @Param("chatMateUuid") UUID chatMateUuid);

    @Query("SELECT i " +
            "FROM MuteInterval i " +
            "JOIN FETCH i.chatMate " +
            "WHERE i.user.uuidId = :userUuid")
    List<MuteInterval> findByUser(@Param("userUuid") UUID userUuid);

    @Modifying
    @Query("DELETE FROM MuteInterval i " +
            "WHERE i.user.uuidId = :uuidId " +
            "AND i.chatMate.uuidId = :chatId")
    void deleteByUsers(
            @Param("uuidId") UUID uuidId,
            @Param("chatId") UUID chatId);

    int deleteByMuteUntilBefore(Instant now);
}
