package com.spandev.dating.repository;

import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AutoPortraitRepository extends JpaRepository<AutoPortrait, Long> {

    AutoPortrait findByUser(User user);

    @Modifying
    @Query("DELETE FROM AutoPortrait a WHERE a.user.id IN :userIds")
    void deleteAllByUserIn(@Param("userIds") List<Long> userIds);
}
