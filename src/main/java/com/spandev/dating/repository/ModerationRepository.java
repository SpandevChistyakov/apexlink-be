package com.spandev.dating.repository;

import com.spandev.dating.entity.Moderation;
import com.spandev.dating.enums.UserField;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ModerationRepository extends JpaRepository<Moderation, Long> {

    Optional<Moderation> findByUserIdAndFieldName(Long userId, UserField fieldName);

    List<Moderation> findAllByUserUuidId(UUID uuidId);
}
