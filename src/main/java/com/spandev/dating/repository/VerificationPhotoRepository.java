package com.spandev.dating.repository;

import com.spandev.dating.entity.UserVerificationPhoto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VerificationPhotoRepository extends JpaRepository<UserVerificationPhoto, Long> {

    @Query(value = """
            SELECT p.*
                                  FROM v1.user_verification_photos p
                                  JOIN v1.users u ON u.id = p.user_id
                                  WHERE (u.photo_verification_status IS NOT NULL AND u.photo_verification_status = 2)
                                  ORDER BY p.id DESC
                                  LIMIT 1
                                  FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<UserVerificationPhoto> findNextForModeration();

    @EntityGraph(attributePaths = "user")
    @Query("SELECT u FROM UserVerificationPhoto u WHERE u.id = :id")
    Optional<UserVerificationPhoto> findByIdWithUser(@Param("id") Long id);
}
