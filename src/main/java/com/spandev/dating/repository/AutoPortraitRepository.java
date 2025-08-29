package com.spandev.dating.repository;

import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutoPortraitRepository extends JpaRepository<AutoPortrait, Long> {

    AutoPortrait findByUser(User user);
}
