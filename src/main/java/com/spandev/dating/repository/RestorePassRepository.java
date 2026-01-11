package com.spandev.dating.repository;

import com.spandev.dating.entity.RestorePass;
import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface RestorePassRepository extends JpaRepository<RestorePass, Long> {

    @Query("SELECT rp FROM RestorePass rp WHERE rp.id = :requestId AND rp.user.uuidId = :userUuid")
    RestorePass findByIdAndUser(@Param("requestId") Long requestId, @Param("userUuid") UUID userUuid);

    RestorePass findByConfirmedFalseAndCanceledFalseAndUser(User user);
}
