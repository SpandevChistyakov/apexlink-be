package com.spandev.dating.repository;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserPhotoRepository extends JpaRepository<UserPhoto, Long> {

    Optional<UserPhoto> findFirstByUser(User user);

    Optional<UserPhoto> findByUserAndDir(User currentUser, String dir);

    @Query("SELECT u.userPhotos FROM User u WHERE u.id = :userId")
    List<UserPhoto> getUserPhotos(@Param("userId") Long userId);

}
