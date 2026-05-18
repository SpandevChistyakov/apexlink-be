package com.spandev.dating.repository;

import com.spandev.dating.entity.MutualLikes;
import com.spandev.dating.entity.User;
import org.springframework.data.domain.Pageable;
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

    @Modifying
    @Query(value = "UPDATE MutualLikes ml SET " +
            "    ml.firstChecked = CASE WHEN ml.firstUser.id = :userId THEN TRUE ELSE ml.firstChecked END, " +
            "    ml.secondChecked = CASE WHEN ml.secondUser.id = :userId THEN TRUE ELSE ml.secondChecked END " +
            "WHERE ml.firstUser.id = :userId OR ml.secondUser.id = :userId")
    void setMutualLikesCheckedByUserId(@Param("userId") Long userId);

    @Query("SELECT ml FROM MutualLikes ml JOIN FETCH ml.firstUser fu JOIN FETCH ml.secondUser su " +
            "WHERE (fu.id = :userId AND su.verified = TRUE) OR (su.id = :userId AND fu.verified = TRUE) " +
            "ORDER BY ml.id DESC")
    List<MutualLikes> findMutualLikeFirstPage(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT ml FROM MutualLikes ml JOIN FETCH ml.firstUser fu JOIN FETCH ml.secondUser su " +
            "WHERE (fu.id = :userId AND su.verified = TRUE) OR (su.id = :userId AND fu.verified = TRUE) " +
            "AND ml.id < :cursor ORDER BY ml.id DESC")
    List<MutualLikes> findMutualLikeNextPage(@Param("userId") Long userId, @Param("cursor") Long cursor, Pageable pageable);
}


