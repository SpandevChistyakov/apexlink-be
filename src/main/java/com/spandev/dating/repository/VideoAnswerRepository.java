package com.spandev.dating.repository;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.VideoAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VideoAnswerRepository extends JpaRepository<VideoAnswer, Long> {

    Optional<VideoAnswer> findByVideoHash(String hash);

    @Query("SELECT v FROM VideoAnswer v WHERE v.user.uuidId = :userUuid")
    List<VideoAnswer> findByUserUuid(@Param("userUuid") UUID userUuid);

    Optional<VideoAnswer> findByUserAndFileName(User user, String fileName);

    @Modifying
    @Query("DELETE FROM VideoAnswer v WHERE v.user.id IN :userIds")
    void deleteAllByUserIn(@Param("userIds") List<Long> userIds);
}
