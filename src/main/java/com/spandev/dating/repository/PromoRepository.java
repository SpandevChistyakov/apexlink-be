package com.spandev.dating.repository;

import com.spandev.dating.entity.Promo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PromoRepository extends JpaRepository<Promo, Long> {

    boolean existsByEmailHash(String emailHash);

    Optional<Promo> findByConfirmToken(UUID confirmToken);

    long countByCityIdAndConfirmedAtIsNotNull(Long cityId);

    @Query("""
            SELECT p FROM Promo p
            WHERE p.cityId = :cityId
              AND p.confirmedAt IS NOT NULL
              AND p.invitedAt IS NULL
            ORDER BY p.confirmedAt ASC
            """)
    List<Promo> findReadyToInvite(@Param("cityId") Long cityId);
}