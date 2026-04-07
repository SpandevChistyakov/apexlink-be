package com.spandev.dating.service.impl;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.*;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.*;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.security.PasswordNotCorrectException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.mapper.PortraitMapper;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.repository.*;
import com.spandev.dating.service.iface.AsyncPhotoService;
import com.spandev.dating.service.iface.MinioService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.util.UtilService;
import com.spandev.dating.validator.iface.CityValidator;
import com.spandev.dating.validator.iface.PersonalDataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.Constants.*;
import static com.spandev.dating.constant.RedisKey.LAST_SEEN_VALUE_PREFIX;
import static com.spandev.dating.constant.RedisKey.USER_LIKES_SET;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final UserSessionRepository sessionRepository;

    private final ProfileViewRepository viewRepository;

    private final UserMapper userMapper;

    private final PortraitMapper portraitMapper;

    private final PersonalDataValidator personalDataValidator;

    private final CityValidator cityValidator;

    private final CityRepository cityRepository;

    private final UtilService utilService;

    private final UserCacheService userCacheService;

    private final AsyncPhotoService asyncPhotoService;

    private final HmacUtil emailHmacUtil;

    private final PasswordEncoder passwordEncoder;

    private final MinioService minioService;

    private final RedisTemplate<String, String> redisTemplate;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final LikeRepository likeRepository;

    @Override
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

    @Override
    @Transactional(readOnly = true)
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

    @Override
    public ResponseEntity<ServerResponse<UserProfileDto>> buildUserProfileDto(UUID profileOwnerUuid, User currentUser) {

        HttpStatus status = HttpStatus.OK;
        ServerResponse<UserProfileDto> resultDto = new ServerResponse<UserProfileDto>().setStatus(Status.SUCCESS);

        try {
            log.info("Построение профиля пользователя: {}, запросил: {}", profileOwnerUuid, currentUser.getUuidId());

            UserProfileDto userProfileDto = getUserProfileDto(profileOwnerUuid, currentUser);
            userProfileDto.setLastActive(getLastActive(profileOwnerUuid));
            setViews(profileOwnerUuid, currentUser, userProfileDto);

            if (!profileOwnerUuid.equals(currentUser.getUuidId())) {
                hideFieldsIfNotMyProfile(userProfileDto);
                setMatch(profileOwnerUuid, currentUser.getUuidId(), userProfileDto);
                setILike(profileOwnerUuid, currentUser, userProfileDto);
            }

            resultDto.setPayload(userProfileDto);
            asyncPhotoService.generateAndCacheVideoUrls(profileOwnerUuid);
        } catch (Exception e) {

            log.error("ОШИБКА! Не могу собрать юзера {}", e.getMessage());
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            resultDto.setStatus(Status.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(resultDto, status);
    }

    private UserProfileDto getUserProfileDto(UUID profileOwnerUuid, User currentUser) {

        UserProfileDto dto;

        try {

            boolean recoveryInProgress = recoveryRepository.getRecoveryStatus();
            if (recoveryInProgress) {

                dto = userCacheService.buildProfileDto(profileOwnerUuid, currentUser);
            } else {

                dto = userCacheService.buildProfileDtoCached(profileOwnerUuid, currentUser);
            }

            return dto;
        } catch (RedisConnectionFailureException e) {

            logAndSetRecoveryStatus();

            return userCacheService.buildProfileDto(profileOwnerUuid, currentUser);
        }
    }

    private void setViews(UUID profileOwnerUuid, User currentUser, UserProfileDto userProfileDto) {

        if (profileOwnerUuid.equals(currentUser.getUuidId())) {

            int newViews = viewRepository.findNewViewsCnt(currentUser.getId());
            int totalViews = viewRepository.findTotalViewsCnt(currentUser.getId());

            userProfileDto
                    .setNewViews(newViews)
                    .setTotalViews(totalViews);
        }
    }

    private void hideFieldsIfNotMyProfile(UserProfileDto profileDto) {

        if (profileDto.getAutoPortrait() != null) {
            profileDto.getAutoPortrait().setUserId(null);
        }

        profileDto
                .setBalance(null)
                .setEmail(null)
                .setBirthDate(null)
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

    private void setMatch(UUID profileOwnerUuid, UUID currentUserUuid, UserProfileDto profileDto) {

        profileDto.setMatch(false);

        String currentUserKey = USER_LIKES_SET + currentUserUuid;
        String targetUserKey = USER_LIKES_SET + profileOwnerUuid;

        boolean profileOwnerLikesMe;
        boolean iLikeProfileOwner;

        boolean recoveryInProgress = recoveryRepository.getRecoveryStatus();
        if (!recoveryInProgress) {

            try {

                profileOwnerLikesMe = Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(targetUserKey, currentUserUuid.toString()));
                iLikeProfileOwner = Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(currentUserKey, profileOwnerUuid.toString()));

                if (profileOwnerLikesMe && iLikeProfileOwner) {
                    profileDto.setMatch(true);
                }
            } catch (Exception e) {

                logAndSetRecoveryStatus();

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

    private void setILike(UUID profileOwnerUuid, User currentUser, UserProfileDto userProfileDto) {

        String cacheKey = USER_LIKES_SET + currentUser.getUuidId();
        try {

            boolean recoveryInProgress = recoveryRepository.getRecoveryStatus();
            if (!recoveryInProgress) {

                boolean iLike = Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(cacheKey, profileOwnerUuid.toString()));
                userProfileDto.setILike(iLike);
            } else {

                setILikeFromDB(currentUser.getUuidId(), profileOwnerUuid, userProfileDto);
            }

        } catch (Exception e) {

            logAndSetRecoveryStatus();
            setILikeFromDB(currentUser.getUuidId(), profileOwnerUuid, userProfileDto);
        }
    }

    private void setILikeFromDB(UUID fromUserUuid, UUID toUserUuid, UserProfileDto userProfileDto) {

        boolean iLike = likeRepository.existsIfILike(fromUserUuid, toUserUuid);
        userProfileDto.setILike(iLike);
    }

    @Override
    public String getLastActive(UUID userUuid) {

        String cacheKey = LAST_SEEN_VALUE_PREFIX + userUuid;

        String rawValue;

        boolean recoveryInProgress = recoveryRepository.getRecoveryStatus();
        if (recoveryInProgress) {

            // Устанавливаем статус OFFLINE
            rawValue = (System.currentTimeMillis() / 1000) - 7200 + "";
        } else {

            try {

                rawValue = redisTemplate.opsForValue().get(cacheKey);
            } catch (Exception e) {

                logAndSetRecoveryStatus();

                // Устанавливаем статус OFFLINE
                rawValue = (System.currentTimeMillis() / 1000) - 7200 + "";
            }
        }

        Long lastSeen = null;

        if (rawValue != null) {

            lastSeen = Long.parseLong(rawValue);
        }

        if (lastSeen == null) {

            User user = userRepository.findByUuidId(userUuid)
                    .orElseThrow(UserNotFoundException::new);
            lastSeen = user.getLastActive();
        }

        long difference = Instant.now().getEpochSecond() - lastSeen;

        String onlineStatus;
        if (difference <= 300) {
            onlineStatus = ONLINE;
        } else if (difference <= 900) {
            onlineStatus = WAS_JUST_ONLINE;
        } else if (difference <= 3600) {
            onlineStatus = WAS_RECENTLY;
        } else {
            onlineStatus = OFFLINE;
        }

        return onlineStatus;
    }

    @Override
    @Transactional
    public ServerResponse<UserProfileDto> updatePersonalData(PersonalDataDto dto, User currentUser) {

        try {

            List<Long> cityIds = new ArrayList<>();
            if (dto.getSecondaryCities() != null && !dto.getSecondaryCities().isEmpty()) {

                cityIds = dto.getSecondaryCities().stream().map(City::getId).toList();
            }

            if (!personalDataValidator.validatePersonalData(dto) ||
                    !cityValidator.validateCity(dto.getMainCity().getId()) ||
                    !cityValidator.validateCities(cityIds)) {

                return new ServerResponse<UserProfileDto>().setStatus(Status.DATA_VALIDATION_ERROR);
            }

            // Загружаем User вместе с secondaryCities
            User userEntity = userRepository.findByIdWithSecondaryCities(currentUser.getId())
                    .orElseThrow(UserNotFoundException::new);

            // Очищаем существующую коллекцию
            userEntity.getSecondaryCities().clear();

            // Если есть новые города, загружаем их из базы
            if (dto.getSecondaryCities() != null && !dto.getSecondaryCities().isEmpty()) {

                List<Long> ids = dto.getSecondaryCities().stream()
                        .map(City::getId)
                        .collect(Collectors.toList());
                List<City> managedCities = cityRepository.findAllById(ids);
                userEntity.setSecondaryCities(managedCities);
            }

            City mainCity = cityRepository.findById(dto.getMainCity().getId()).orElseThrow();
            userEntity.setName(dto.getName())
                    .setBirthDate(dto.getBirthDate())
                    .setMainCity(mainCity);

            applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(userEntity.getId()));

            PortraitDto portraitDto = portraitMapper.toDto(userEntity.getAutoPortrait());
            UserProfileDto userDto = userMapper.buildUserProfileDto(userEntity, userEntity.getEmailHash());
            setViews(currentUser.getUuidId(), currentUser, userDto);
            userDto.setAutoPortrait(portraitDto);

            userCacheService.evictProfileCache(userEntity.getUuidId());

            return new ServerResponse<UserProfileDto>().setPayload(userDto).setStatus(Status.SUCCESS);
        } catch (Exception e) {

            log.error("ОШИБКА! Не могу обновить данные {}", e.getMessage());
            return new ServerResponse<UserProfileDto>().setStatus(Status.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional
    public void updateUserProfileStatus(List<Integer> statuses, User currentUser) {

        List<ReadinessStatuses> userStatuses = new ArrayList<>();
        for (int status : statuses) {
            userStatuses.add(ReadinessStatuses.fromId(status));
        }

        User user = userRepository.findById(currentUser.getId()).orElseThrow();

        user.setReadinessStatuses(userStatuses);
        applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));

        boolean recoveryInProgress = recoveryRepository.getRecoveryStatus();
        if (recoveryInProgress) return;

        try {
            userCacheService.evictProfileCache(user.getUuidId());
        } catch (Exception e) {

            logAndSetRecoveryStatus();
        }
    }

    private void logAndSetRecoveryStatus() {

        log.warn("Ошибка! Redis недоступен. Переключаю флаг восстановления в TRUE");
        recoveryRepository.setRecoveryStatusTrue();
    }

    @Override
    @Transactional
    public void updVisibilitySettings(User currentUser, ProfileVisibilitySettingsDto visibilitySettingsDto) {

        User user = userRepository.findByUuidId(currentUser.getUuidId()).orElseThrow(() ->
                new UserNotFoundException("Не могу найти пользователя с UUID " + currentUser.getUuidId())
        );
        user
                .setHideFromUnregistered(visibilitySettingsDto.getHideFromUnregistered())
                .setRespectMyAgeRange(visibilitySettingsDto.getRespectMyAgeRange())
                .setIncognito(visibilitySettingsDto.getIncognito());

        userCacheService.evictProfileCache(user.getUuidId());
        applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
    }

    @Override
    @Transactional
    public ServerResponse<UserProfileDto> updateMainData(UserProfileDto dto, User currentUser) {

        User userEntity = userRepository.findByUuidId(currentUser.getUuidId())
                .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с UUID " + currentUser.getUuidId()));

        List<Goal> userGoals = new ArrayList<>();
        for (int goal : dto.getGoals()) {
            userGoals.add(Goal.fromId(goal));
        }

        List<Professions> userProfessions = new ArrayList<>();
        for (int profession : dto.getProfessions()) {
            userProfessions.add(Professions.fromId(profession));
        }

        List<Interests> userInterests = new ArrayList<>();
        for (int interest : dto.getInterests()) {
            userInterests.add(Interests.fromId(interest));
        }

        List<Languages> userLanguages = new ArrayList<>();
        for (int language : dto.getLanguages()) {
            userLanguages.add(Languages.fromId(language));
        }

        userEntity
                .setPartnerAgeFrom(dto.getPartnerAgeFrom())
                .setPartnerAgeTo(dto.getPartnerAgeTo())
                .setRelations(Relations.fromId(dto.getRelations()))
                .setChildren(Children.fromId(dto.getChildren()))
                .setGoals(userGoals)
                .setSmoking(Smoking.fromId(dto.getSmoking()))
                .setAlcohol(Alcohol.fromId(dto.getAlcohol()))
                .setPets(Pets.fromId(dto.getPets()))
                .setProfessions(userProfessions)
                .setInterests(userInterests)
                .setLanguages(userLanguages);

        UserProfileDto newUser = userMapper.buildUserProfileDto(userEntity, userEntity.getEmailHash());
        userCacheService.evictProfileCache(userEntity.getUuidId());
        applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(userEntity.getId()));

        return new ServerResponse<UserProfileDto>().setPayload(newUser).setStatus(Status.SUCCESS);

    }

    @Override
    @Transactional
    public ServerResponse<UserProfileDto> updateUserData(ProfileFieldDto dto, User currentUser) {

        String data = utilService.sanitizeProfileFieldText(dto.getData());

        try {

            log.info("Иду за пользователем в базу. ID: {}", currentUser.getId());
            User userEntity = userRepository.findByUuidId(currentUser.getUuidId())
                    .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с UUID " + currentUser.getUuidId()));

            log.info("Пользователя получил.");

            updField(dto.getField(), data, userEntity);

            log.debug("Хочу смапить пользователя на UserProfileDto");
            UserProfileDto newUser = userMapper.buildUserProfileDto(userEntity, userEntity.getEmailHash());
            log.debug("УСПЕШНО! UserProfileDto создал. Возвращаю");

            userCacheService.evictProfileCache(userEntity.getUuidId());

            return new ServerResponse<UserProfileDto>().setPayload(newUser).setStatus(Status.SUCCESS);
        } catch (UserNotFoundException e) {

            log.error("Не нашел пользователя с ID {}, {}", currentUser.getId(), e.getMessage());
            return new ServerResponse<UserProfileDto>().setStatus(Status.USER_NOT_FOUND);
        } catch (Exception e) {

            log.error("ОШИБКА. {}", e.getMessage());
            return new ServerResponse<UserProfileDto>().setStatus(Status.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional
    public void updNotificationPolicies(User currentUser, NotificationPoliciesDto notificationPoliciesDto) {

        User user = userRepository.findByUuidId(currentUser.getUuidId()).orElseThrow(() ->
                new UserNotFoundException("Не могу найти пользователя с UUID " + currentUser.getUuidId())
        );
        user
                .setNotifyMessages(notificationPoliciesDto.getNotifyMessages())
                .setNotifyGuests(notificationPoliciesDto.getNotifyGuests())
                .setNotifyLikes(notificationPoliciesDto.getNotifyLikes())
                .setNotifyGifts(notificationPoliciesDto.getNotifyGifts());

        userCacheService.evictProfileCache(user.getUuidId());
    }

    @Override
    @Transactional
    public ServerResponse<Void> freeze(User currentUser, String password) {

        User user = userRepository.findByUuidId(currentUser.getUuidId()).orElseThrow(UserNotFoundException::new);

        boolean passwordCorrect = passwordEncoder.matches(password, user.getPasswordHash());
        if (!passwordCorrect) {

            throw new PasswordNotCorrectException();
        }

        user.setActive(false);
        sessionRepository.deleteAllByUser(user.getUuidId());
        userCacheService.evictProfileCache(user.getUuidId());
        applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public ServerResponse<Void> delete(User currentUser, String password) {

        User user = userRepository.findByUuidId(currentUser.getUuidId()).orElseThrow(UserNotFoundException::new);

        boolean passwordCorrect = passwordEncoder.matches(password, user.getPasswordHash());
        if (!passwordCorrect) {

            throw new PasswordNotCorrectException();
        }

        String dirToDelete = user.getUuidId().toString();
        Long idToDelete = user.getId();

        userCacheService.evictProfileCache(user.getUuidId());
        userRepository.deleteByUuid(user.getUuidId());
        applicationEventPublisher.publishEvent(new UserEvents.UserDeletedEvent(idToDelete));
        minioService.deleteUserData(dirToDelete);

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    private void updField(String field, String data, User userEntity) {

        if (field.equals("aboutMe")) {

            log.debug("Хочу обновить поле aboutMe");
            userEntity.setAboutMe(data.isEmpty() ? null : data);
        } else if (field.equals("aboutPartner")) {

            log.debug("Хочу обновить поле aboutPartner");
            userEntity.setAboutPartner(data.isEmpty() ? null : data);
        }
    }

}