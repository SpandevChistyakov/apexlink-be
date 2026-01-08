package com.spandev.dating.repository;

import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailAvailabilityRepository extends JpaRepository<User, Long> {

    @Query(value = """
            SELECT EXISTS(
                SELECT 1 FROM v1.users WHERE email_hash = :emailHash
            ) OR EXISTS(
                SELECT 1 FROM v1.reserved_users WHERE email_hash = :emailHash
            ) OR EXISTS(
                SELECT 1 FROM v1.change_email_request 
                WHERE new_email_hash = :emailHash AND completed = FALSE
            )
            """, nativeQuery = true)
    boolean isEmailInUse(@Param("emailHash") String emailHash);
}
