package com.spandev.dating.service.util;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.FieldModerationStatsDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.dto.view.ViewStatsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.*;
import com.spandev.dating.service.iface.AsyncPhotoService;
import com.spandev.dating.service.iface.UserCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.Constants.*;
import static com.spandev.dating.constant.RedisKey.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserUtil {

    private final UserRepository userRepository;

    private final HmacUtil emailHmacUtil;

    private final FavoriteRepository favoriteRepository;

    private final RecoveryStatusCache recoveryStatusCache;

    private final RedisTemplate<String, String> redisTemplate;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final UserCacheService userCacheService;

    private final CacheUtil cacheUtil;

    private final ProfileViewRepository viewRepository;

    private final FieldModerationStatsUtil fieldModerationStatsUtil;

    private final LikeRepository likeRepository;

    private final AsyncPhotoService asyncPhotoService;

    @Transactional(readOnly = true)
    public Optional<User> findByUuidId(UUID uuidId) {

        log.info("Поиск пользователя по uuidId: {}", uuidId);

        Optional<User> user = userRepository.findByUuidId(uuidId);

        log.info(user.isPresent()
                        ? "Найден пользователь с ID: {}"
                        : "Пользователь с uuidId {} не найден",
                user.map(User::getId).orElse(null), uuidId);

        return user;
    }

    public Optional<User> findByEmail(String email) {

        log.info("Поиск пользователя по email: {}", email);

        String emailHash = emailHmacUtil.hmacForEmail(email);
        Optional<User> user = userRepository.findByEmailHash(emailHash);

        log.info(user.isPresent()
                        ? "Найден пользователь с ID: {}"
                        : "Пользователь с email {} не найден",
                user.map(User::getId).orElse(null), email);

        return user;
    }

    public void userNotBlockedMeFlow(User currentUser, UserProfileDto profileDto, UUID ownerUuid, ServerResponse<UserProfileDto> resultDto) {

        Long lastSeenTimestamp = getLastSeenTimestamp(ownerUuid);
        String lastActive = calculateOnlineStatus(lastSeenTimestamp);

        boolean favorite = favoriteRepository.existsByUserUuidIdAndTargetUserUuidId(currentUser.getUuidId(), ownerUuid);
        profileDto
                .setFavorite(favorite)
                .setLastActive(lastActive);

        setViewsData(ownerUuid, currentUser, profileDto);

        if (!ownerUuid.equals(currentUser.getUuidId())) {
            hideFieldsIfNotMyProfile(profileDto);
            setILike(ownerUuid, currentUser, profileDto);
            if (profileDto.isILike()) {

                setMatch(ownerUuid, currentUser.getUuidId(), profileDto);
            } else {

                profileDto.setMatch(false);
            }
        }

        resultDto.setPayload(profileDto);
        asyncPhotoService.generateAndCacheVideoUrls(ownerUuid);
    }

    public int getFavoriteCnt(User currentUser) {

        String cacheKey = USER_FAVORITE_SET + currentUser.getUuidId();
        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            return favoriteRepository.countByUserUuidId(currentUser.getUuidId());
        } else {

            try {

                Boolean keyExists = redisTemplate.hasKey(cacheKey);
                if (keyExists) {

                    Set<String> set = redisTemplate.opsForSet().members(cacheKey);
                    return set == null || set.isEmpty() ? 0 : set.size();
                } else {

                    List<UUID> favorites = favoriteRepository.findAllFavorites(currentUser.getUuidId());
                    List<String> toCache = favorites.stream().map(String::valueOf).toList();
                    if (!toCache.isEmpty()) {

                        redisTemplate.opsForSet().add(cacheKey, toCache.toArray(new String[0]));
                    }
                    return favorites.size();
                }
            } catch (Exception e) {

                recoveryRepository.setRecoveryStatus(true);
                return favoriteRepository.countByUserUuidId(currentUser.getUuidId());
            }
        }
    }

    public UserProfileDto getUserProfileDto(UUID profileOwnerUuid, User currentUser) {

        UserProfileDto dto;

        try {

            boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
            if (recoveryInProgress) {

                dto = userCacheService.buildProfileDto(profileOwnerUuid, currentUser);
            } else {

                dto = userCacheService.buildProfileDtoCached(profileOwnerUuid, currentUser);
            }

            return dto;
        } catch (RedisConnectionFailureException e) {

            logAndSetRecoveryStatus(e);
            return userCacheService.buildProfileDto(profileOwnerUuid, currentUser);
        }
    }

    private ViewStatsDto getViewsDto(UUID profileOwnerUuid, User currentUser) {

        if (!profileOwnerUuid.equals(currentUser.getUuidId())) return null;

        String cacheKey = USER_VIEWS_STATS + currentUser.getUuidId();

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            log.debug("Recovery in progress. Fetching views data from DB");
            return getViewsFromDB(currentUser);
        } else {

            try {

                Map<Object, Object> entries;
                entries = redisTemplate.opsForHash().entries(cacheKey);

                if (!entries.isEmpty()) {
                    log.debug("View stats got from redis for userUuid {}", currentUser.getUuidId());
                    return buildViewStatsFromRedis(entries);
                }

                log.debug("View stats not found in redis for userUuid {}", currentUser.getUuidId());
                ViewStatsDto viewStatsDto = getViewsFromDB(currentUser);
                cacheUtil.saveViewStatsToRedis(currentUser.getUuidId(), viewStatsDto);

                return viewStatsDto;
            } catch (Exception e) {

                log.debug("Redis unavailable. Fetching views data from DB");
                recoveryRepository.setRecoveryStatus(true);
                return getViewsFromDB(currentUser);
            }
        }
    }

    private ViewStatsDto getViewsFromDB(User currentUser) {

        int newViews = viewRepository.findNewViewsCnt(currentUser.getId());
        int totalViews = viewRepository.findTotalViewsCnt(currentUser.getId());

        return new ViewStatsDto()
                .setNewViews(newViews)
                .setTotalViews(totalViews);
    }

    private ViewStatsDto buildViewStatsFromRedis(Map<Object, Object> entries) {

        return new ViewStatsDto()
                .setTotalViews(getIntFromRedis(entries, "totalViews"))
                .setNewViews(getIntFromRedis(entries, "newViews"));
    }

    private int getIntFromRedis(Map<Object, Object> entries, String key) {

        Object value = entries.get(key);
        return value != null ? Integer.parseInt(value.toString()) : 0;
    }

    public void hideFieldsIfNotMyProfile(UserProfileDto profileDto) {

        FieldModerationStatsDto statsDto = fieldModerationStatsUtil.getStats(profileDto.getUuid());

        if (statsDto != null) {

            Map<String, FieldModerationStatsDto.FieldModerationData> statsMap = statsDto.getModerationStatsMap();

//            if (profileDto.getAutoPortrait() != null) {
//                PortraitDto portrait = profileDto.getAutoPortrait();
//                portrait.setUserId(null);
//
//                hideIfNotApproved(portrait.getHobbies(), statsMap, "hobbies", portrait::setHobbies);
//                hideIfNotApproved(portrait.getWeekendIdeal(), statsMap, "weekendIdeal", portrait::setWeekendIdeal);
//                hideIfNotApproved(portrait.getCulturalTaste(), statsMap, "culturalTaste", portrait::setCulturalTaste);
//                hideIfNotApproved(portrait.getCurrentDream(), statsMap, "currentDream", portrait::setCurrentDream);
//                hideIfNotApproved(portrait.getWorkPassion(), statsMap, "workPassion", portrait::setWorkPassion);
//                hideIfNotApproved(portrait.getChosenSuperpower(), statsMap, "chosenSuperpower", portrait::setChosenSuperpower);
//                hideIfNotApproved(portrait.getTimeTravelDestination(), statsMap, "timeTravelDestination", portrait::setTimeTravelDestination);
//                hideIfNotApproved(portrait.getDreamDinnerGuest(), statsMap, "dreamDinnerGuest", portrait::setDreamDinnerGuest);
//                hideIfNotApproved(portrait.getOneRuleAsRuler(), statsMap, "oneRuleAsRuler", portrait::setOneRuleAsRuler);
//            }

            hideIfNotApproved(profileDto.getAboutMe(), statsMap, "aboutMe", profileDto::setAboutMe);
            hideIfNotApproved(profileDto.getAboutPartner(), statsMap, "aboutPartner", profileDto::setAboutPartner);
        }

        clearPrivateFields(profileDto);
    }

    private void hideIfNotApproved(String value, Map<String, FieldModerationStatsDto.FieldModerationData> statsMap,
                                   String fieldName, Consumer<String> setter) {

        if (value == null || value.isEmpty()) return;
        FieldModerationStatsDto.FieldModerationData data = statsMap.get(fieldName);
        if (data == null || data.getFinalStatus() != FinalModerationStatus.APPROVED) {
            setter.accept(null);
        }
    }

    private void clearPrivateFields(UserProfileDto profileDto) {

        profileDto
                .setBalance(null)
                .setEmail(null)
                .setBirthDate(null)
                .setAttachmentType(null)
                .setConflictStyle(null)
                .setActive(null)
                .setIncognito(null)
                .setHideFromNoPhoto(null)
                .setHideFromUnregistered(null)
                .setHideFromUnverified(null)
                .setRespectMyAgeRange(null)
                .setNotifyMessages(null)
                .setNotifyGuests(null)
                .setNotifyLikes(null)
                .setNotifyGifts(null)
                .setProfileVersion(null)
                .setNewViews(null);
    }

    public void setMatch(UUID profileOwnerUuid, UUID currentUserUuid, UserProfileDto profileDto) {

        profileDto.setMatch(false);

        String currentUserKey = USER_LIKES_SET + currentUserUuid;
        String targetUserKey = USER_LIKES_SET + profileOwnerUuid;

        boolean profileOwnerLikesMe;
        boolean iLikeProfileOwner;

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (!recoveryInProgress) {

            try {

                Boolean currentUserKeyExists = redisTemplate.hasKey(currentUserKey);
                Boolean targetUserKeyExists = redisTemplate.hasKey(targetUserKey);
                if (currentUserKeyExists && targetUserKeyExists) {

                    profileOwnerLikesMe = Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(targetUserKey, currentUserUuid.toString()));
                    iLikeProfileOwner = Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(currentUserKey, profileOwnerUuid.toString()));

                    if (profileOwnerLikesMe && iLikeProfileOwner) {

                        profileDto.setMatch(true);
                    }
                } else {

                    setMatchFromPG(profileOwnerUuid, currentUserUuid, profileDto);
                }
            } catch (Exception e) {

                logAndSetRecoveryStatus(e);
                setMatchFromPG(profileOwnerUuid, currentUserUuid, profileDto);
            }

        } else {

            setMatchFromPG(profileOwnerUuid, currentUserUuid, profileDto);
        }
    }

    private void setMatchFromPG(UUID profileOwnerUuid, UUID currentUserUuid, UserProfileDto profileDto) {

        boolean isMutual = likeRepository.existsMutualLikeByUuids(List.of(currentUserUuid, profileOwnerUuid));
        profileDto.setMatch(isMutual);
    }

    public void setILike(UUID profileOwnerUuid, User currentUser, UserProfileDto userProfileDto) {

        String cacheKey = USER_LIKES_SET + currentUser.getUuidId();
        try {

            boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
            if (!recoveryInProgress) {

                Boolean keyExists = redisTemplate.hasKey(cacheKey);
                if (keyExists) {

                    boolean iLike = Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(cacheKey, profileOwnerUuid.toString()));
                    userProfileDto.setILike(iLike);
                } else {

                    List<UUID> uuidLikeList = likeRepository.findAllUserUuids(currentUser.getUuidId());
                    List<String> strLikeList = uuidLikeList.stream().map(String::valueOf).toList();
                    if (!strLikeList.isEmpty()) {

                        redisTemplate.opsForSet().add(cacheKey, strLikeList.toArray(new String[0]));
                    }
                    userProfileDto.setILike(strLikeList.contains(String.valueOf(profileOwnerUuid)));
                }
            } else {

                setILikeFromDB(currentUser.getUuidId(), profileOwnerUuid, userProfileDto);
            }

        } catch (Exception e) {

            logAndSetRecoveryStatus(e);
            setILikeFromDB(currentUser.getUuidId(), profileOwnerUuid, userProfileDto);
        }
    }

    private void setILikeFromDB(UUID fromUserUuid, UUID toUserUuid, UserProfileDto userProfileDto) {

        boolean iLike = likeRepository.existsIfILike(fromUserUuid, toUserUuid);
        userProfileDto.setILike(iLike);
    }

    public Map<UUID, Long> getLastSeenTimestampsBatch(List<UUID> userUuids) {

        Map<UUID, Long> result = new HashMap<>();
        List<UUID> missingUuids;

        // Try to get from Redis first (if not in recovery mode)
        if (!recoveryStatusCache.getRecoveryStatus()) {
            try {
                Map<UUID, Long> cachedTimestamps = getFromCacheBatch(userUuids);
                result.putAll(cachedTimestamps);

                // Track which users were not found in cache
                missingUuids = userUuids.stream()
                        .filter(uuid -> !cachedTimestamps.containsKey(uuid))
                        .collect(Collectors.toList());
            } catch (Exception e) {
                log.error("Redis batch operation failed, falling back to database", e);
                recoveryRepository.setRecoveryStatus(true);
                missingUuids = new ArrayList<>(userUuids);
            }
        } else {
            missingUuids = new ArrayList<>(userUuids);
        }

        // Get missing timestamps from database
        if (!missingUuids.isEmpty()) {
            Map<UUID, Long> dbTimestamps = getFromDatabaseBatch(missingUuids);
            result.putAll(dbTimestamps);
        }

        return result;
    }

    private Map<UUID, Long> getFromCacheBatch(List<UUID> userUuids) {

        Map<UUID, Long> result = new HashMap<>();

        // Use Redis pipeline for batch operations
        List<Object> results = redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            for (UUID uuid : userUuids) {
                String cacheKey = LAST_SEEN_VALUE_PREFIX + uuid.toString();
                byte[] keyBytes = cacheKey.getBytes();
                connection.get(keyBytes);
            }
            return null;
        });

        // Process results
        for (int i = 0; i < userUuids.size(); i++) {
            Object value = results.get(i);
            if (value != null) {
                try {
                    Long timestamp = Long.parseLong(value.toString());
                    result.put(userUuids.get(i), timestamp);
                } catch (NumberFormatException e) {
                    log.warn("Invalid timestamp format for user {}: {}", userUuids.get(i), value);
                }
            }
        }

        log.debug("Cache hit for {}/{} users", result.size(), userUuids.size());
        return result;
    }

    private Map<UUID, Long> getFromDatabaseBatch(List<UUID> userUuids) {

        log.debug("Fetching last seen from database for {} users", userUuids.size());
        List<User> users = userRepository.findAllByUuidIdIn(userUuids);

        return users.stream()
                .collect(Collectors.toMap(
                        User::getUuidId,
                        User::getLastActive,
                        (existing, replacement) -> existing));
    }

    public Long getLastSeenTimestamp(UUID userUuid) {
        // Try Redis first
        Long cachedTimestamp = getFromCache(userUuid);
        if (cachedTimestamp != null) {
            return cachedTimestamp;
        }

        // Fallback to database
        return getFromDatabase(userUuid);
    }

    private Long getFromDatabase(UUID userUuid) {

        log.debug("Fetching last seen from database for user {}", userUuid);

        User user = userRepository.findByUuidId(userUuid)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userUuid));

        return user.getLastActive();
    }

    private Long getFromCache(UUID userUuid) {

        if (recoveryStatusCache.getRecoveryStatus()) return null;

        try {
            String cacheKey = LAST_SEEN_VALUE_PREFIX + userUuid;
            String value = redisTemplate.opsForValue().get(cacheKey);
            if (value != null) {
                return Long.parseLong(value);
            }
        } catch (Exception e) {
            logAndSetRecoveryStatus(e);
        }

        return null;
    }

    public void setViewsData(UUID profileOwnerUuid, User currentUser, UserProfileDto userDto) {

        ViewStatsDto viewStatsDto = getViewsDto(profileOwnerUuid, currentUser);
        if (viewStatsDto != null) {
            userDto
                    .setTotalViews(viewStatsDto.getTotalViews())
                    .setNewViews(viewStatsDto.getNewViews());
        }
    }

    public String calculateOnlineStatus(Long lastSeenTimestamp) {

        if (lastSeenTimestamp == null) {
            log.warn("Last seen timestamp is null, returning OFFLINE");
            return OFFLINE;
        }

        long currentTime = Instant.now().getEpochSecond();
        long difference = currentTime - lastSeenTimestamp;

        if (difference < 0) {
            log.warn("Last seen timestamp is in the future: {}", lastSeenTimestamp);
            return OFFLINE;
        }

        if (difference <= ONLINE_THRESHOLD_SECONDS) {
            return ONLINE;
        } else if (difference <= JUST_ONLINE_THRESHOLD_SECONDS) {
            return WAS_JUST_ONLINE;
        } else if (difference <= RECENTLY_THRESHOLD_SECONDS) {
            return WAS_RECENTLY;
        } else {
            return OFFLINE;
        }
    }

    public void updField(String field, String data, User userEntity) {

        if (field.equals("aboutMe")) {

            log.debug("Хочу обновить поле aboutMe");
            userEntity.setAboutMe(data.isEmpty() ? null : data);
        } else if (field.equals("aboutPartner")) {

            log.debug("Хочу обновить поле aboutPartner");
            userEntity.setAboutPartner(data.isEmpty() ? null : data);
        }
    }

    private void logAndSetRecoveryStatus(Exception e) {

        log.warn("Ошибка! Redis недоступен. Переключаю флаг восстановления в TRUE. {}", e.getMessage());
        recoveryRepository.setRecoveryStatus(true);
    }
}
