package com.spandev.dating.service.iface;

import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;

import java.util.List;
import java.util.UUID;

public interface UserCacheService {

    UserProfileDto buildProfileDtoCached(UUID uuid, User currentUser);

    void evictProfileCache(UUID uuid);

    List<VideoAnswerDto> generateUserVideoUrls(UUID userUuid);

    void evictVideoCache(UUID uuid);

    void evictAllPhotoUrlsCacheByUserUuid(UUID userUuid);

    void evictAllProfilesCache();
}
