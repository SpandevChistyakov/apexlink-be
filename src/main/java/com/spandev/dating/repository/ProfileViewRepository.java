package com.spandev.dating.repository;

import com.spandev.dating.entity.ProfileView;
import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ProfileViewRepository extends JpaRepository<ProfileView, Long> {

    @Query("SELECT COUNT(v) FROM ProfileView v WHERE v.viewed.uuidId = :userUuid AND v.checked = FALSE")
    int findAllUncheckedByUser(@Param("userUuid") UUID userUuid);

    List<ProfileView> findAllByViewed(User currentUser);

    @Modifying
    @Query("DELETE FROM ProfileView v WHERE v.viewedAt < :delPoint")
    int deleteOldViews(@Param("delPoint") Instant delPoint);
}
