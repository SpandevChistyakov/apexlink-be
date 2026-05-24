package com.spandev.dating.repository;

import com.spandev.dating.entity.BlackList;
import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BlackListRepository extends JpaRepository<BlackList, Long> {

    void deleteByInitUserAndTargetUser(User initUser, User targetUser);

    Optional<BlackList> findByInitUserAndTargetUser(User currentUser, User target);

    @Query("SELECT bl.targetUser.uuidId FROM BlackList bl WHERE bl.initUser = :initUser")
    List<UUID> findByInitUser(@Param("initUser") User initUser);
}
