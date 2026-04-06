package com.spandev.dating.service.impl;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.dto.user.UserInteractionUrlsDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.*;
import com.spandev.dating.entity.cacheRecovery.CacheableRecovery;
import com.spandev.dating.entity.cacheRecovery.RedisTemplateRecovery;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.enums.ReadinessStatuses;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.photo.MainPhotoNotFoundException;
import com.spandev.dating.exception.photo.UserHasNoPhotoException;
import com.spandev.dating.mapper.CityMapper;
import com.spandev.dating.mapper.PortraitMapper;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.mapper.VideoAnswerMapper;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.repository.*;
import com.spandev.dating.service.iface.MinioService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.CacheUtil;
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

import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserCacheServiceImpl implements UserCacheService {

    private final UserRepository userRepository;

    private final UserPhotoRepository photoRepository;

    private final CacheUtil cacheUtil;

    private final UserMapper userMapper;

    private final AutoPortraitRepository autoPortraitRepository;

    private final PortraitMapper portraitMapper;

    private final CityMapper cityMapper;

    private final VideoAnswerRepository videoAnswerRepository;

    private final VideoAnswerMapper videoAnswerMapper;

    private final MinioService minioService;

    private final RedisTemplate<String, UserPhotoUrl> redisTemplate;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final RedisTemplateRecoveryRepository templateRecoveryRepository;

    private final CacheableRecoveryRepository cacheableRecoveryRepository;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    @Value("${app.cache.interaction-url-ttl}")
    private int interactionUrlTtl;

    @Value("${app.cache.video-url-ttl}")
    private int videoUrlTtl;

    @Value("${app.minio.user.videos.bucket}")
    private String userVideoBucket;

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

        log.info("Пошел в базу за пользователем");
        User user = getUser(uuid);
        correctCitiesAndStatuses(user);

        AutoPortrait portrait = autoPortraitRepository.findByUser(user);
        PortraitDto portraitDto = portraitMapper.toDto(portrait);
        UserProfileDto userProfileDto = userMapper.buildUserProfileDto(user, currentUser.getEmailHash());
        userProfileDto.setAutoPortrait(portraitDto);
        List<CityDto> cityDtoList = buildCityDtoList(user);
        CityDto mainCity = cityMapper.cityToCityDto(user.getMainCity());
        userProfileDto
                .setSecondaryCities(cityDtoList)
                .setMainCity(mainCity)
                .setPhotoAccessVersion(user.getPhotoAccessVersion());

        return userProfileDto;
    }

    private User getUser(UUID uuid) {

        log.debug("Получение пользователя по UUID: {}", uuid);

        return userRepository.findByUuidId(uuid)
                .orElseThrow(() -> {
                    log.error("Пользователь с UUID {} не найден", uuid);
                    return new NoSuchElementException("Не могу найти пользователя с UUID " + uuid);
                });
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

                String path = userUuid + "/" + answer.getFileName();
                String url = minioService.generatePresignedUrl(userVideoBucket, path, videoUrlTtl);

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
    @Cacheable(value = "interactionUrls", key = "{#user.getAvatar()}")
    public UserInteractionUrlsDto getPreviewGalleryUrlsFromCache(User user) {

        log.info("Cache miss. Генерирую interactionUrls пользователя {}", user.getUuidId());
        return getPreviewUrls(user);
    }

    @Override
    public UserInteractionUrlsDto getPreviewUrls(User user) {

        UUID userUuid = user.getUuidId();
        UserInteractionUrlsDto urlsDto = new UserInteractionUrlsDto();

        UserPhoto mainPhoto = photoRepository.findMainPhotoByUserId(user.getId());
        if (mainPhoto == null) {

            log.error("Не могу найти главное фото пользователя с ID {}", user.getId());
            throw new MainPhotoNotFoundException();
        }

        // Для десктопа
        String galleryDt2x = cacheUtil.generatePhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_DT_2X, interactionUrlTtl);
        String galleryDt3x = cacheUtil.generatePhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_DT_3X, interactionUrlTtl);

        // Для мобилок
        String galleryMb2x = cacheUtil.generatePhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_MB_2X, interactionUrlTtl);
        String galleryMb3x = cacheUtil.generatePhotoUrl(userUuid, mainPhoto, PhotoSize.GALLERY_MB_3X, interactionUrlTtl);

        urlsDto
                .setDt2x(galleryDt2x)
                .setDt3x(galleryDt3x)
                .setMb2x(galleryMb2x)
                .setMb3x(galleryMb3x);

        return urlsDto;
    }

    @Override
    public void evictAllPhotoUrlsCacheByUserUuid(UUID userUuid) {

        String cacheKey = USER_PHOTO_URL_KEY + userUuid;
        try {

            boolean recoveryInProgress = templateRecoveryRepository.getRecoveryStatus();
            if (recoveryInProgress) return;

            redisTemplate.delete(cacheKey);
        } catch (Exception e) {

            RedisTemplateRecovery recovery = new RedisTemplateRecovery()
                    .setOpsFor("n/a")
                    .setOperation("delete")
                    .setCacheKey(cacheKey)
                    .setCacheValue("all");

            recoveryRepository.save(recovery);

            log.error("ОШИБКА! Redis недоступен. Переключаю флаг восстановления в TRUE");
            templateRecoveryRepository.setRecoveryStatusTrue();
        }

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
    public void evictVideoCache(UUID userUuid) {

        evictWithFallback("videos", userUuid.toString(),
                () -> cacheUtil.evictVideoCache(userUuid));
    }

    @Override
    public void evictAllProfilesCache() {

        evictWithFallback("profiles", "allEntries", cacheUtil::evictAllProfilesCache);
    }

    private void evictWithFallback(String cacheName, String cacheKey, Runnable evictAction) {

        boolean recoveryInProgress = templateRecoveryRepository.getRecoveryStatus();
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
        templateRecoveryRepository.setRecoveryStatusTrue();
    }

    private void saveCacheableRecovery(String cacheName, String cacheKey) {

        CacheableRecovery recovery = new CacheableRecovery()
                .setCacheName(cacheName)
                .setCacheKey(cacheKey);

        cacheableRecoveryRepository.save(recovery);
    }

}
