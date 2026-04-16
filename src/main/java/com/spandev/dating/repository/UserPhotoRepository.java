package com.spandev.dating.repository;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserPhotoRepository extends JpaRepository<UserPhoto, Long> {

    Optional<UserPhoto> findFirstByUser(User user);

    @Query("SELECT u FROM UserPhoto u WHERE u.user.id = :userId AND u.dir <> :avatar ORDER BY u.id LIMIT 1")
    UserPhoto findFirstByUserNotMain(@Param("userId") Long userId, @Param("avatar") String avatar);

    Optional<UserPhoto> findByUserAndDir(User currentUser, String dir);

    @Transactional(readOnly = true)
    @Query("SELECT u.userPhotos FROM User u WHERE u.id = :userId")
    List<UserPhoto> getUserPhotos(@Param("userId") Long userId);

    @Query("SELECT u FROM UserPhoto u WHERE u.user.id = :userId ORDER BY u.id")
    List<UserPhoto> getUserPhotosOrderedById(@Param("userId") Long userId);

    Optional<UserPhoto> findByUserAndId(User currentUser, Long photoId);

    @Query("SELECT COUNT(u.id) FROM UserPhoto u WHERE u.user.id = :userId")
    int getPhotoCountByUser(@Param("userId") Long userId);

    Optional<UserPhoto> findByPhotoHash(String photoHash);

    @Query("SELECT u FROM UserPhoto u WHERE u.user.id = :userId AND u.isAvatar = true")
    UserPhoto findMainPhotoByUserId(@Param("userId") Long userId);

    @Query("SELECT up FROM UserPhoto up JOIN FETCH up.user u WHERE u.uuidId IN :uuids AND up.isAvatar = true")
    List<UserPhoto> findMainPhotosByUserIds(@Param("uuids") List<UUID> uuids);

    @Query("SELECT u.user.id as userId, COUNT(u.id) as photoCnt FROM UserPhoto u WHERE u.user.id IN :userIds GROUP BY u.user.id")
    List<Object[]> getPhotoCountByUserBatch(@Param("userIds") List<Long> userIds);

    @Modifying
    @Query("DELETE FROM UserPhoto up WHERE up.user.id IN :userIds")
    void deleteAllByUserIn(@Param("userIds") List<Long> userIds);
}
