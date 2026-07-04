package com.spandev.dating.repository;

import com.spandev.dating.entity.ProfileView;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ProfileViewRepository extends JpaRepository<ProfileView, Long> {

    @Modifying
    @Query("DELETE FROM ProfileView v " +
            "WHERE v.viewedAt < :delPoint")
    int deleteOldViews(@Param("delPoint") Instant delPoint);

    @Query("SELECT v " +
            "FROM ProfileView v " +
            "WHERE v.viewed.id = :viewedId " +
            "AND v.viewer.deletedAt IS NULL " +
            "AND v.viewer.id = :viewerId " +
            "AND v.checked = FALSE")
    List<ProfileView> findUncheckedByViewerAndViewed(@Param("viewerId") Long viewerId, @Param("viewedId") Long viewedId);

    @Query("SELECT COUNT(DISTINCT v.viewer.id) " +
            "FROM ProfileView v " +
            "WHERE v.viewed.id = :userId " +
            "AND v.viewer.deletedAt IS NULL " +
            "AND v.viewer.verified = TRUE")
    int findTotalViewsCnt(@Param("userId") Long userId);

    @Query("SELECT COUNT(DISTINCT v.viewer.id) " +
            "FROM ProfileView v " +
            "WHERE v.viewed.id = :userId " +
            "AND v.checked = FALSE " +
            "AND v.viewer.deletedAt IS NULL " +
            "AND v.viewer.verified = TRUE")
    int findNewViewsCnt(@Param("userId") Long userId);

    @Modifying
    @Query("UPDATE ProfileView v " +
            "SET v.checked = TRUE " +
            "WHERE v.viewed.id = :userId " +
            "AND v.checked = FALSE")
    int setAllCheckedByUser(@Param("userId") Long userId);

    @Query("SELECT pv " +
            "FROM ProfileView pv " +
            "JOIN FETCH pv.viewer vr " +
            "WHERE vr.deletedAt IS NULL " +
            "AND pv.viewed.id = :userId " +
            "AND pv.id IN (SELECT MAX(pv2.id) " +
            "FROM ProfileView pv2 " +
            "WHERE pv.viewer.verified = TRUE " +
            "AND pv2.viewed.id = :userId " +
            "GROUP BY pv2.viewer.id) " +
            "ORDER BY pv.id DESC")
    List<ProfileView> findFirstPage(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT pv " +
            "FROM ProfileView pv " +
            "JOIN FETCH pv.viewer vr " +
            "WHERE vr.deletedAt IS NULL " +
            "AND pv.viewed.id = :userId " +
            "AND pv.id < :cursor " +
            "AND pv.id IN (SELECT MAX(pv2.id) " +
            "FROM ProfileView pv2 " +
            "WHERE pv.viewer.verified = TRUE " +
            "AND pv2.viewed.id = :userId " +
            "GROUP BY pv2.viewer.id) " +
            "ORDER BY pv.id DESC")
    List<ProfileView> findNextPage(@Param("userId") Long userId, @Param("cursor") Long cursor, Pageable pageable);

}
