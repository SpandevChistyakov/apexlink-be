package com.spandev.dating.service.impl;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.VideoAnswer;
import com.spandev.dating.enums.ReadinessStatuses;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.UserHasNoPhotoException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.mapper.CityMapper;
import com.spandev.dating.mapper.PortraitMapper;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.mapper.VideoAnswerMapper;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.repository.AutoPortraitRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.repository.VideoAnswerRepository;
import com.spandev.dating.service.CacheUtilService;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.iface.MinioService;
import com.spandev.dating.service.iface.UserCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

import static com.spandev.dating.constant.RedisKey.USER_FULL_PHOTO_URL_KEY;
import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserCacheServiceImpl implements UserCacheService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final AutoPortraitRepository autoPortraitRepository;

    private final PortraitMapper portraitMapper;

    private final CityMapper cityMapper;

    private final CacheUtilService cacheUtilService;

    private final VideoAnswerRepository videoAnswerRepository;

    private final VideoAnswerMapper videoAnswerMapper;

    private final MinioService minioService;

    private final RedisTemplate<String, UserPhotoUrl> redisTemplate;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Value("${app.cache.photo-url-ttl}")
    private int urlTtl;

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

    private UserProfileDto buildProfileDto(UUID uuid, User currentUser) {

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
                .setMainCity(mainCity);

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
    public ResponseEntity<ServerResponse<UserPhotoUrl>> generateUserFullViewPhotoUrls(UUID userUuid) {

        String cacheKey = USER_FULL_PHOTO_URL_KEY + userUuid;
        UserPhotoUrl cachedUrl = redisTemplate.opsForValue().get(cacheKey);

        if (cachedUrl != null && cachedUrl.getExpiresAt() > (System.currentTimeMillis())) {

            log.info("Cache hit для FULL VIEW PhotoUrls пользователя {}", userUuid);
            ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>()
                    .setPayload(cachedUrl)
                    .setStatus(Status.SUCCESS);

            return new ResponseEntity<>(response, HttpStatus.OK);
        }

        try {

            User user = userRepository.findByUuidId(userUuid)
                    .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с uuidId " + userUuid));

            if (user.getAvatar().equals("default")) {

                throw new UserHasNoPhotoException("Пользователь еще не загрузил фото");
            }

            UserPhotoUrl photoUrl = new UserPhotoUrl();
            TreeMap<String, Map<String, String>> photos = new TreeMap<>();
            photoUrl.setPhotoUrls(photos);

            cacheUtilService.setPhotoUrls(user, photos);
            photoUrl.setPhotoAccessVersion(user.getPhotoAccessVersion());

            photoUrl
                    .setUserUuid(user.getUuidId())
                    .setExpiresAt(System.currentTimeMillis() + (urlTtl * 1000L));

            cacheUtilService.saveToCache(user.getUuidId(), photoUrl);

            ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>().setPayload(photoUrl).setStatus(Status.SUCCESS);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (UserNotFoundException e) {

            log.error("Не могу найти пользователя с uuidId {}", userUuid);
            ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>().setStatus(Status.USER_NOT_FOUND);
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        } catch (UserHasNoPhotoException e) {

            log.info("Пользователь с uuidId {} еще не загрузил фото", userUuid);
            ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>().setStatus(Status.USER_HAS_NO_PHOTO);
            return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_ENTITY);
        }
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "videos", key = "{#userUuid}")
    public List<VideoAnswerDto> generateUserVideoUrls(UUID userUuid) {

        List<VideoAnswerDto> resList = new ArrayList<>();

        log.info("Cache miss. Генерирую ссылки на видео пользователя {}", userUuid);
        List<VideoAnswer> answers = videoAnswerRepository.findByUserUuid(userUuid);

        if (!answers.isEmpty()) {

            for (VideoAnswer answer : answers) {

                String path = userUuid + "/" + answer.getFileName();
                String url = minioService.generatePresignedUrl(userVideoBucket, path, videoUrlTtl);

                VideoAnswerDto answerDto = videoAnswerMapper.toDto(answer);
                answerDto.setUrl(url);

                resList.add(answerDto);
            }
        }

        return resList;
    }

    @Override
    public void evictAllPhotoUrlsCacheByUserUuid(UUID userUuid) {

        redisTemplate.delete(USER_FULL_PHOTO_URL_KEY + userUuid);
        redisTemplate.delete(USER_PHOTO_URL_KEY + userUuid);
    }

    @Override
    @CacheEvict(value = "videos", key = "#uuid")
    public void evictVideoCache(UUID uuid) {

        log.info("Кэш видео инвалидирован для UUID: {}", uuid);
    }


    @Override
    @CacheEvict(value = "profiles", key = "#uuid")
    public void evictProfileCache(UUID uuid) {

        log.info("Кэш профиля инвалидирован для UUID: {}", uuid);
    }

    @Override
    @CacheEvict(value = "profiles", allEntries = true)
    public void evictAllProfilesCache() {

        log.warn("Весь кэш профилей инвалидирован!");
    }
}
