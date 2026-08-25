package com.spandev.dating.repository;

import com.spandev.dating.entity.SoundNotificationSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SoundNotificationSettingsRepository extends JpaRepository<SoundNotificationSettings, Long> {

    @Query("SELECT s FROM SoundNotificationSettings s WHERE s.user.uuidId = :uuidId")
    Optional<SoundNotificationSettings> findByUserUuid(@Param("uuidId") UUID uuidId);
}
