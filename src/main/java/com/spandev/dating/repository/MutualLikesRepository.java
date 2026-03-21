package com.spandev.dating.repository;

import com.spandev.dating.entity.MutualLikes;
import com.spandev.dating.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MutualLikesRepository extends JpaRepository<MutualLikes, Long> {

    @Query("SELECT ml FROM MutualLikes ml " +
            "JOIN FETCH ml.firstUser fu " +
            "JOIN FETCH ml.secondUser su " +
            "WHERE fu.uuidId = :userUuid OR su.uuidId = :userUuid")
    List<MutualLikes> findAllByUserUuid(@Param("userUuid") UUID userUuid);

    @Query("SELECT ml FROM MutualLikes ml " +
            "JOIN FETCH ml.firstUser fu " +
            "JOIN FETCH ml.secondUser su " +
            "WHERE fu.uuidId IN :uuids OR su.uuidId IN :uuids")
    List<MutualLikes> findAllByUserUuids(@Param("uuids") List<UUID> uuids);

    @Modifying
    @Query("DELETE FROM MutualLikes ml WHERE ml.firstUser = :firstUser AND ml.secondUser = :secondUser")
    void deleteByFirstUserAndSecondUser(@Param("firstUser") User firstUser, @Param("secondUser") User secondUser);
}


