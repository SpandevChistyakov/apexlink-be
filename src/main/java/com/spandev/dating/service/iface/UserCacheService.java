package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.model.UserPhotoUrl;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

public interface UserCacheService {

    UserProfileDto buildProfileDtoCached(UUID uuid, User currentUser);

    void evictProfileCache(UUID uuid);

    ResponseEntity<ServerResponse<UserPhotoUrl>> generateUserFullViewPhotoUrls(UUID userUuid);

    List<VideoAnswerDto> generateUserVideoUrls(UUID userUuid);

    void evictVideoCache(UUID uuid);

    void evictAllPhotoUrlsCacheByUserUuid(UUID userUuid);

    void evictAllProfilesCache();
}
