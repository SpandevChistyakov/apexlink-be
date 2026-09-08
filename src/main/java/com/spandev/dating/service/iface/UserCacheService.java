package com.spandev.dating.service.iface;

import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.dto.user.UserGalleryUrlsDto;
import com.spandev.dating.dto.user.UserInteractionUrlsDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.GalleryUser;
import com.spandev.dating.entity.User;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface UserCacheService {

    UserProfileDto buildProfileDtoCached(UUID uuid, User currentUser);

    UserProfileDto buildProfileDto(UUID uuid, User currentUser);

    UserInteractionUrlsDto getPreviewUrls(User user);

    void evictProfileCache(UUID uuid);

    // URLS для страниц галерея, гости
    UserInteractionUrlsDto getPreviewGalleryUrlsFromCache(User viewer);

    // заблюренные URLS для страницы вы нравитесь для пользователя без премиум подписки
    UserInteractionUrlsDto getPreviewGalleryBlurredUrlsFromCache(User admirer);

    Map<Long, UserInteractionUrlsDto> getPreviewBlurredUrlsBatch(List<User> users);

    void evictPreviewGalleryUrls(User user);

    void evictBlurredGalleryUrls(User user);

    List<VideoAnswerDto> getUserVideoUrlsFromCache(UUID userUuid);

    List<VideoAnswerDto> generateUserVideoUrls(UUID userUuid);

    Map<Long, UserInteractionUrlsDto> getPreviewUrlsBatch(List<User> users);

    void evictSoundSettingsCache(UUID userUuid);

    void evictThumbnailUrlCache(UUID userUuid);

    void evictUserGalleryUrlsCache(UUID userUuid);

    void evictVideoCache(UUID uuid);

    void evictNotificationsCntCache(UUID uuid);

    void deleteByKeyFromRedisTemplate(String cacheKey);

    void evictAllProfilesCache();

    void saveCacheableRecovery(String cacheName, String cacheKey);

    UserGalleryUrlsDto getUserGalleryUrlsFromCache(GalleryUser galleryUser);

    String getVerificationPhotoUrlFromCache(UUID userUuid);
}
