package com.spandev.dating.repository;

import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailHash(String emailHash);

    Optional<User> findTopByOrderByIdDesc();

    Optional<User> findByUuidId(UUID uuid);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.secondaryCities WHERE u.id = :id")
    Optional<User> findByIdWithSecondaryCities(@Param("id") Long id);
}
