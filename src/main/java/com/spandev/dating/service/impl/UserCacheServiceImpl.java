package com.spandev.dating.service.impl;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.dto.user.UserGalleryUrlsDto;
import com.spandev.dating.dto.user.UserInteractionUrlsDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.*;
import com.spandev.dating.entity.cacheRecovery.CacheableRecovery;
import com.spandev.dating.entity.cacheRecovery.RedisTemplateRecovery;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.enums.ReadinessStatuses;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.photo.MainPhotoNotFoundException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.mapper.CityMapper;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.mapper.VideoAnswerMapper;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.repository.*;
import com.spandev.dating.service.iface.S3StorageService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.CacheUtil;
import com.spandev.dating.service.util.HmacUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

import static com.spandev.dating.constant.RedisKey.USER_GALLERY_URLS;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserCacheServiceImpl implements UserCacheService {

    private final UserRepository userRepository;

    private final UserPhotoRepository photoRepository;

    private final CacheUtil cacheUtil;

    private final UserMapper userMapper;

    private final CityMapper cityMapper;

    private final VideoAnswerRepository videoAnswerRepository;

    private final VideoAnswerMapper videoAnswerMapper;

    private final S3StorageService storageService;

    private final RedisTemplate<String, UserPhotoUrl> redisTemplate;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final RedisTemplateRecoveryRepository templateRecoveryRepository;

    private final CacheableRecoveryRepository cacheableRecoveryRepository;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RecoveryStatusCache recoveryStatusCache;

    private final ProfileViewRepository viewRepository;

    private final HmacUtil hmacUtil;

    @Value("${app.cache.interaction-url-ttl}")
    private int interactionUrlTtl;

    @Value("${app.cache.video-url-ttl}")
    private int videoUrlTtl;

    @Value("${app.presigned-url.gallery-presigned-url-ttl}")
    private int galleryPresignedUrlTtl;

    @Value("${app.minio.user.videos.bucket}")
    private String userVideoBucket;

    @Value("${app.minio.user.verification_photos.bucket}")
    private String userVerificationPhotosBucket;

    @Override
    @Transactional
    @Cacheable(value = "profiles", key = "{#uuid}")
    public UserProfileDto buildProfileDtoCached(UUID uuid, User currentUser) {

        log.info("Cache miss - создаю DTO пользователя с UUID: {}", uuid);
        return buildProfileDto(uuid, currentUser);
    }

    @Override
    @Transactional
    public UserProfileDto buildProfileDto(UUID uuid, User currentUser) {

        User user = getUser(uuid);

        if (
            // если пользователь не авторизован
                (currentUser == null ||
                        // или это не мой профиль и я простой пользователь (не админ/модератор)
                        (!currentUser.getUuidId().equals(uuid) && currentUser.getAccessType().isAppUser())
                ) &&
                        // и запрашиваемый пользователь удален
                        user.getDeletedAt() != null) {

            return new UserProfileDto().setDeleted(true);
        }

        correctCitiesAndStatuses(user);

        UserProfileDto userProfileDto = userMapper.buildUserProfileDto(user);
        List<CityDto> cityDtoList = buildCityDtoList(user);
        setViews(userProfileDto, user.getId());
        CityDto mainCity = cityMapper.cityToCityDto(user.getMainCity());
        int verifiedPhotosCnt = photoRepository.countByUserIdAndFinalStatus(user.getId(), FinalModerationStatus.APPROVED);
        userProfileDto
                .setVerifiedPhotosCnt(verifiedPhotosCnt)
                .setSecondaryCities(cityDtoList)
                .setMainCity(mainCity)
                .setPhotoAccessVersion(user.getPhotoAccessVersion());

        return userProfileDto;
    }

    private User getUser(UUID uuid) {

        log.debug("Получение пользователя по UUID: {}", uuid);
        return userRepository.findByUuidId(uuid).orElseThrow(UserNotFoundException::new);
    }

    private void correctCitiesAndStatuses(User user) {

        if (user.getPremium().isBefore(Instant.now())) {

            boolean userChanged = false;
            if (!user.getSecondaryCities().isEmpty()) {

                user.setSecondaryCities(Collections.emptyList());
                userChanged = true;
            }

            if (user.getReadinessStatuses().size() > 3) {

                List<ReadinessStatuses> statuses = user.getReadinessStatuses().subList(0, 3);
                user.setReadinessStatuses(statuses);
                userChanged = true;
            }

            if (userChanged) {

                applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
            }
        }
    }

    private List<CityDto> buildCityDtoList(User user) {

        List<CityDto> list = new ArrayList<>();

        if (!user.getSecondaryCities().isEmpty()) {

            for (City c : user.getSecondaryCities()) {

                CityDto dto = cityMapper.cityToCityDto(c);
                list.add(dto);
            }
        }

        return list;
    }

    private void setViews(UserProfileDto dto, Long userId) {

        int newViews = viewRepository.findNewViewsCnt(userId);
        int totalViews = viewRepository.findTotalViewsCnt(userId);
        dto
                .setNewViews(newViews)
                .setTotalViews(totalViews);
    }

    @Override
    @Cacheable(value = "videos", key = "{#userUuid}")
    public List<VideoAnswerDto> getUserVideoUrlsFromCache(UUID userUuid) {

        log.info("Cache miss. Генерирую ссылки на видео пользователя {}", userUuid);
        return generateUserVideoUrls(userUuid);
    }

    @Override
    public List<VideoAnswerDto> generateUserVideoUrls(UUID userUuid) {

        List<VideoAnswerDto> resList = new ArrayList<>();

        List<VideoAnswer> answers = videoAnswerRepository.findByUserUuid(userUuid);

        if (!answers.isEmpty()) {

            for (VideoAnswer answer : answers) {

                String rootDir = hmacUtil.sha256(String.valueOf(userUuid));
                String path = rootDir + "/" + answer.getFileName();
                String url = storageService.generatePresignedUrl(userVideoBucket, path, videoUrlTtl);

                VideoAnswerDto answerDto = videoAnswerMapper.toDto(answer);
                answerDto
                        .setUrl(url)
                        .setExpiresAt(Instant.now().getEpochSecond() + videoUrlTtl);

                resList.add(answerDto);
            }
        }

        return resList;
    }

    @Override
    @Cacheable(value = "interactionBlurredUrls", key = "{#user.getAvatar()}")
    public UserInteractionUrlsDto getPreviewGalleryBlurredUrlsFromCache(User user) {

        log.info("Cache miss. Генерирую interactionBlurredUrls пользователя {}", user.getUuidId());
        return getPreviewBlurredUrls(user);
    }

    private UserInteractionUrlsDto getPreviewBlurredUrls(User user) {

        UUID userUuid = user.getUuidId();
        UserInteractionUrlsDto urlsDto = new UserInteractionUrlsDto();

        Optional<UserPhoto> optMainPhoto = photoRepository.findMainPhotoByUserId(user.getId());
        if (optMainPhoto.isEmpty()) {

            logAndThrowException(user);
        }

        UserPhoto mainPhoto = optMainPhoto.orElseThrow(MainPhotoNotFoundException::new);
        enrichBlurredUrlsDto(userUuid, mainPhoto, urlsDto);

        return urlsDto;
    }

    @Override
    public Map<Long, UserInteractionUrlsDto> getPreviewBlurredUrlsBatch(List<User> users) {

        List<UUID> uuids = users.stream().map(User::getUuidId).toList();
        Map<Long, UserInteractionUrlsDto> urlsDtoMap = new HashMap<>();

        FinalModerationStatus status = FinalModerationStatus.APPROVED;
        List<UserPhoto> mainPhotos = photoRepository.findMainPhotosByUserIdsAndStatus(uuids, status);
        for (UserPhoto mainPhoto : mainPhotos) {

            if (mainPhoto == null) continue;

            UUID userUuid = mainPhoto.getUser().getUuidId();
            Long userId = mainPhoto.getUser().getId();
            UserInteractionUrlsDto urlsDto = new UserInteractionUrlsDto();
            enrichBlurredUrlsDto(userUuid, mainPhoto, urlsDto);

            urlsDtoMap.put(userId, urlsDto);
        }

        return urlsDtoMap;
    }

    @Override
    @Cacheable(value = "verificationPhotoUrl", key = "#userUuid")
    public String getVerificationPhotoUrlFromCache(UUID userUuid) {

        log.info("Cache miss. Генерирую verificationPhotoUrl пользователя {}", userUuid);
        String rootDir = hmacUtil.sha256(String.valueOf(userUuid));
        String obj = rootDir + "/verification_" + userUuid + ".webp";
        return storageService.generatePresignedUrl(userVerificationPhotosBucket, obj, galleryPresignedUrlTtl);
    }

    @Override
    @Cacheable(value = "interactionUrls", key = "{#user.getAvatar()}")
    public UserInteractionUrlsDto getPreviewGalleryUrlsFromCache(User user) {

        log.info("Cache miss. Генерирую interactionUrls пользователя {}", user.getUuidId());
        return getPreviewUrls(user);
    }

    @Override
    public UserInteractionUrlsDto getPreviewUrls(User user) {

        UUID userUuid = user.getUuidId();
        UserInteractionUrlsDto urlsDto = new UserInteractionUrlsDto();

        Optional<UserPhoto> optMainPhoto = photoRepository.findMainPhotoByUserId(user.getId());
        if (optMainPhoto.isEmpty()) {

            logAndThrowException(user);
        }

        UserPhoto mainPhoto = optMainPhoto.orElseThrow(MainPhotoNotFoundException::new);
        enrichUrlsDto(userUuid, mainPhoto, urlsDto);

        return urlsDto;
    }

    @Override
    @Cacheable(value = USER_GALLERY_URLS, key = "#galleryUser.getUuidId()")
    public UserGalleryUrlsDto getUserGalleryUrlsFromCache(GalleryUser galleryUser) {

        log.info("Cache miss. Генерирую galleryUrls пользователя {}", galleryUser.getUuidId());
        return enrichGalleryUrls(galleryUser);
    }

    private UserGalleryUrlsDto enrichGalleryUrls(GalleryUser galleryUser) {

        UserGalleryUrlsDto dto = new UserGalleryUrlsDto();
        UUID userUuid = UUID.fromString(galleryUser.getUuidId());
        String dir = galleryUser.getAvatar();

        // Для галереи десктопа
        String galleryDt2x = cacheUtil.genGalleryUrl(userUuid, dir, PhotoSize.GALLERY_DT_2X, galleryPresignedUrlTtl);
        String galleryDt3x = cacheUtil.genGalleryUrl(userUuid, dir, PhotoSize.GALLERY_DT_3X, galleryPresignedUrlTtl);

        // Для главной десктопа
        String mainDt2x = cacheUtil.genGalleryUrl(userUuid, dir, PhotoSize.USER_PROFILE_DT_2X, galleryPresignedUrlTtl);
        String mainDt3x = cacheUtil.genGalleryUrl(userUuid, dir, PhotoSize.USER_PROFILE_DT_3X, galleryPresignedUrlTtl);


        dto
                .setDt2x(galleryDt2x)
                .setDt3x(galleryDt3x)
                .setMainDt2x(mainDt2x)
                .setMainDt3x(mainDt3x);

        return dto;
    }

    @Override
    public Map<Long, UserInteractionUrlsDto> getPreviewUrlsBatch(List<User> users) {

        List<UUID> userUuids = users.stream().map(User::getUuidId).toList();
        Map<Long, UserInteractionUrlsDto> resMap = new HashMap<>();

        FinalModerationStatus status = FinalModerationStatus.APPROVED;
        List<UserPhoto> mainPhotos = photoRepository.findMainPhotosByUserIdsAndStatus(userUuids, status);

        for (UserPhoto mainPhoto : mainPhotos) {

            if (mainPhoto == null) continue;

            UserInteractionUrlsDto urlsDto = new UserInteractionUrlsDto();
            UUID userUuid = mainPhoto.getUser().getUuidId();
            Long userId = mainPhoto.getUser().getId();

            enrichUrlsDto(userUuid, mainPhoto, urlsDto);

            resMap.put(userId, urlsDto);
        }

        return resMap;
    }

    private void enrichUrlsDto(UUID userUuid, UserPhoto mainPhoto, UserInteractionUrlsDto urlsDto) {

        // Для десктопа
        String galleryDt2x = cacheUtil.generatePhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_DT_2X, interactionUrlTtl);
        String galleryDt3x = cacheUtil.generatePhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_DT_3X, interactionUrlTtl);

        // Для мобилок
        String galleryMb2x = cacheUtil.generatePhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_MB_2X, interactionUrlTtl);
        String galleryMb3x = cacheUtil.generatePhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_MB_3X, interactionUrlTtl);

        // При переходе в интерфейс чата нужен превью
        String thumbnail2x = cacheUtil.generatePhotoUrl(userUuid, mainPhoto, PhotoSize.THUMB_DT_2X, interactionUrlTtl);

        urlsDto
                .setDt2x(galleryDt2x)
                .setDt3x(galleryDt3x)
                .setMb2x(galleryMb2x)
                .setMb3x(galleryMb3x)
                .setTm2x(thumbnail2x);
    }

    private void enrichBlurredUrlsDto(UUID userUuid, UserPhoto mainPhoto, UserInteractionUrlsDto urlsDto) {

        // Для десктопа
        String galleryBlurredDt2x = cacheUtil.generateBlurredPhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_BLURRED_DT_2X, interactionUrlTtl);
        String galleryBlurredDt3x = cacheUtil.generateBlurredPhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_BLURRED_DT_3X, interactionUrlTtl);

        // Для мобилок
        String galleryBlurredMb2x = cacheUtil.generateBlurredPhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_BLURRED_MB_2X, interactionUrlTtl);
        String galleryBlurredMb3x = cacheUtil.generateBlurredPhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_BLURRED_MB_3X, interactionUrlTtl);

        urlsDto
                .setDt2x(galleryBlurredDt2x)
                .setDt3x(galleryBlurredDt3x)
                .setMb2x(galleryBlurredMb2x)
                .setMb3x(galleryBlurredMb3x);
    }

    @Override
    public void deleteByKeyFromRedisTemplate(String cacheKey) {

        try {

            boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
            if (recoveryInProgress) {

                saveRecoveryData(cacheKey);
                return;
            }

            redisTemplate.delete(cacheKey);
        } catch (Exception e) {

            saveRecoveryData(cacheKey);

            log.error("ОШИБКА! Redis недоступен. Переключаю флаг восстановления в TRUE");
            templateRecoveryRepository.setRecoveryStatus(true);
        }
    }

    private void saveRecoveryData(String cacheKey) {

        RedisTemplateRecovery recovery = new RedisTemplateRecovery()
                .setOpsFor("n/a")
                .setOperation("delete")
                .setCacheKey(cacheKey)
                .setCacheValue("all");

        recoveryRepository.save(recovery);
    }

    @Override
    public void evictBlurredGalleryUrls(User user) {

        evictWithFallback("interactionBlurredUrls", user.getAvatar(),
                () -> cacheUtil.evictBlurredGalleryUrls(user));
    }

    @Override
    public void evictPreviewGalleryUrls(User user) {

        evictWithFallback("interactionUrls", user.getAvatar(),
                () -> cacheUtil.evictPreviewGalleryUrls(user));
    }

    @Override
    public void evictProfileCache(UUID userUuid) {

        evictWithFallback("profiles", userUuid.toString(),
                () -> cacheUtil.evictProfileCache(userUuid));
    }

    @Override
    public void evictSoundSettingsCache(UUID userUuid) {

        evictWithFallback("globalSoundSettings", userUuid.toString(),
                () -> cacheUtil.evictSoundSettingsCache(userUuid));
    }

    @Override
    public void evictThumbnailUrlCache(UUID userUuid) {

        evictWithFallback("thumbnailAvatarUrl", userUuid.toString(),
                () -> cacheUtil.evictThumbnailUrlCache(userUuid));
    }

    @Override
    public void evictUserGalleryUrlsCache(UUID userUuid) {

        evictWithFallback(USER_GALLERY_URLS, userUuid.toString(),
                () -> cacheUtil.evictUserGalleryUrlCache(userUuid));
    }

    @Override
    public void evictVideoCache(UUID userUuid) {

        evictWithFallback("videos", userUuid.toString(),
                () -> cacheUtil.evictVideoCache(userUuid));
    }

    @Override
    public void evictNotificationsCntCache(UUID userUuid) {

        evictWithFallback("notificationsCnt", userUuid.toString(),
                () -> cacheUtil.evictNotificationsCntCache(userUuid));
    }

    @Override
    public void evictAllProfilesCache() {

        evictWithFallback("profiles", "allEntries", cacheUtil::evictAllProfilesCache);
    }

    private void evictWithFallback(String cacheName, String cacheKey, Runnable evictAction) {

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            saveCacheableRecovery(cacheName, cacheKey);
            return;
        }

        try {

            evictAction.run();
        } catch (Exception e) {

            handleRedisUnavailable();
            saveCacheableRecovery(cacheName, cacheKey);
        }
    }

    private void handleRedisUnavailable() {

        log.warn("Ошибка! Redis недоступен. Устанавливаю флаг восстановления в TRUE, пишу в таблицу CacheableRecovery");
        templateRecoveryRepository.setRecoveryStatus(true);
    }

    @Override
    public void saveCacheableRecovery(String cacheName, String cacheKey) {

        CacheableRecovery recovery = new CacheableRecovery()
                .setCacheName(cacheName)
                .setCacheKey(cacheKey);

        cacheableRecoveryRepository.save(recovery);
    }

    private void logAndThrowException(User user) {

        log.error("Не могу найти главное фото пользователя с ID {}", user.getId());
        throw new MainPhotoNotFoundException();
    }

}
