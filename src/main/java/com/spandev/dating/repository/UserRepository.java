package com.spandev.dating.repository;

import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findTopByOrderByIdDesc();

    Optional<User> findByUuidId(UUID uuid);
}
