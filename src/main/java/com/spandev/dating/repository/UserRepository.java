package com.spandev.dating.repository;

import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailHash(String emailHash);

    Optional<User> findTopByOrderByIdDesc();

    @EntityGraph(attributePaths = {"userPhotos"})
    Optional<User> findByUuidId(UUID uuid);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.secondaryCities WHERE u.id = :id")
    Optional<User> findByIdWithSecondaryCities(@Param("id") Long id);

    @Modifying
    @Query("DELETE FROM User u WHERE u.uuidId = :uuidId")
    void deleteByUuid(@Param("uuidId") UUID uuidId);

    @Query("SELECT u FROM User u WHERE u.uuidId IN :userUuids")
    List<User> findByUuidIdIn(@Param("userUuids") Set<UUID> userUuids);

    List<User> findAllByUuidIdIn(List<UUID> userUuids);
}
