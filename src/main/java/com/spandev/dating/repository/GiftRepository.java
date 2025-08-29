package com.spandev.dating.repository;

import com.spandev.dating.entity.Gift;
import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GiftRepository extends JpaRepository<Gift, Long> {

    List<Gift> findByToUser(User user);
}
