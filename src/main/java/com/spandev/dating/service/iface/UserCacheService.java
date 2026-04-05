package com.spandev.dating.service.iface;

import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.dto.user.UserInteractionUrlsDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;

import java.util.List;
import java.util.UUID;

public interface UserCacheService {

    UserProfileDto buildProfileDtoCached(UUID uuid, User currentUser);

    UserProfileDto buildProfileDto(UUID uuid, User currentUser);

    UserInteractionUrlsDto getPreviewUrls(User user);

    void evictProfileCache(UUID uuid);

    // URLS для страниц галерея, гости, вы нравитесь, вам нравятся, взаимные симпатии
    UserInteractionUrlsDto getPreviewGalleryUrlsFromCache(User viewer);

    void evictPreviewGalleryUrls(User user);

    List<VideoAnswerDto> getUserVideoUrlsFromCache(UUID userUuid);

    List<VideoAnswerDto> generateUserVideoUrls(UUID userUuid);

    void evictVideoCache(UUID uuid);

    void evictAllPhotoUrlsCacheByUserUuid(UUID userUuid);

    void evictAllProfilesCache();
}
