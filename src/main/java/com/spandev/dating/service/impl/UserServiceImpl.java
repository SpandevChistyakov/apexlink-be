package com.spandev.dating.service.impl;

import com.spandev.dating.adminService.iface.TextModerationService;
import com.spandev.dating.dto.BlackLIstDto;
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
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.BlackListService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.util.UserUtil;
import com.spandev.dating.service.util.UtilService;
import com.spandev.dating.validator.iface.CityValidator;
import com.spandev.dating.validator.iface.PersonalDataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.RedisKey.FIELDS_MODERATION_STATS;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final PortraitMapper portraitMapper;

    private final PersonalDataValidator personalDataValidator;

    private final CityValidator cityValidator;

    private final CityRepository cityRepository;

    private final UtilService utilService;

    private final UserCacheService userCacheService;

    private final PasswordEncoder passwordEncoder;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RecoveryStatusCache recoveryStatusCache;

    private final TextModerationService moderationService;

    private final BlackListService blackListService;

    private final UserUtil util;

    @Override
    public ResponseEntity<ServerResponse<UserProfileDto>> buildUserProfileDto(UUID profileOwnerUuid, User currentUser) {

        HttpStatus status = HttpStatus.OK;
        ServerResponse<UserProfileDto> resultDto = new ServerResponse<UserProfileDto>().setStatus(Status.SUCCESS);

        boolean notVerified = !currentUser.getVerified();
        boolean notMyProfile = !currentUser.getUuidId().equals(profileOwnerUuid);
        if (notVerified && notMyProfile) {

            resultDto
                    .setPayload(null)
                    .setStatus(Status.NOT_VERIFIED);
            return new ResponseEntity<>(resultDto, HttpStatus.OK);
        }

        try {
            log.info("Построение профиля пользователя: {}, запросил: {}", profileOwnerUuid, currentUser.getUuidId());

            UserProfileDto userProfileDto = util.getUserProfileDto(profileOwnerUuid, currentUser);
            if (profileOwnerUuid.equals(currentUser.getUuidId())) {

                int favoriteCnt = util.getFavoriteCnt(currentUser);
                userProfileDto
                        .setFavoriteCnt(favoriteCnt);
            }

            BlackLIstDto bl = blackListService.isInBlackList(currentUser, profileOwnerUuid);

            if (!bl.isHeBlockedMe()) {

                util.userNotBlockedMeFlow(currentUser, userProfileDto, profileOwnerUuid, resultDto);
            } else {

                resultDto.setPayload(new UserProfileDto().setUuid(profileOwnerUuid));
            }
        } catch (Exception e) {

            log.error("ОШИБКА! Не могу собрать юзера {}", e.getMessage());
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            resultDto.setStatus(Status.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(resultDto, status);
    }

    @Override
    public ResponseEntity<ServerResponse<UserProfileDto>> buildUserProfileDto(UUID profileOwnerUuid) {

        HttpStatus status = HttpStatus.OK;
        ServerResponse<UserProfileDto> resultDto = new ServerResponse<UserProfileDto>().setStatus(Status.SUCCESS);

        UserProfileDto userProfileDto = util.getUserProfileDto(profileOwnerUuid, null);
        util.hideFieldsIfNotMyProfile(userProfileDto);
        Long lastSeenTimestamp = util.getLastSeenTimestamp(profileOwnerUuid);
        String lastActive = util.calculateOnlineStatus(lastSeenTimestamp);
        userProfileDto.setLastActive(lastActive);
        resultDto.setPayload(userProfileDto);

        return new ResponseEntity<>(resultDto, status);
    }

    @Override
    public String getLastActive(UUID userUuid) {

        Long lastSeenTimestamp = util.getLastSeenTimestamp(userUuid);
        return util.calculateOnlineStatus(lastSeenTimestamp);
    }

    @Override
    public Map<UUID, String> getLastActiveBatch(List<UUID> userUuids) {

        if (userUuids == null || userUuids.isEmpty()) {
            return Map.of();
        }

        log.debug("Batch fetching last active for {} users", userUuids.size());

        // Get timestamps from cache/DB
        Map<UUID, Long> timestamps = util.getLastSeenTimestampsBatch(userUuids);

        // Convert timestamps to status strings
        return timestamps.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> util.calculateOnlineStatus(entry.getValue())
                ));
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
            util.setViewsData(currentUser.getUuidId(), currentUser, userDto);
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

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) return;

        try {
            userCacheService.evictProfileCache(user.getUuidId());
        } catch (Exception e) {

            logAndSetRecoveryStatus(e);
        }
    }

    private void logAndSetRecoveryStatus(Exception e) {

        log.warn("Ошибка! Redis недоступен. Переключаю флаг восстановления в TRUE. {}", e.getMessage());
        recoveryRepository.setRecoveryStatus(true);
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
                .setChildren(Children.fromId(dto.getChildren()))
                .setGoal(Goal.fromId(dto.getGoal()))
                .setAttachmentType(AttachmentType.fromId(dto.getAttachmentType()))
                .setConflictStyle(ConflictStyle.fromId(dto.getConflictStyle()))
                .setCommunicationFormat(CommunicationFormat.fromId(dto.getCommunicationFormat()))
                .setTravelStyle(TravelStyle.fromId(dto.getTravelStyle()))
                .setHumorStyle(HumorStyle.fromId(dto.getHumorStyle()))
                .setSocialEnergy(SocialEnergy.fromId(dto.getSocialEnergy()))
                .setPlanningStyle(PlanningStyle.fromId(dto.getPlanningStyle()))
                .setLifePace(LifePace.fromId(dto.getLifePace()))
                .setSmoking(Smoking.fromId(dto.getSmoking()))
                .setAlcohol(Alcohol.fromId(dto.getAlcohol()))
                .setPets(Pets.fromId(dto.getPets()))
                .setProfessions(userProfessions)
                .setInterests(userInterests)
                .setLanguages(userLanguages);

        UserProfileDto newUser = userMapper.buildUserProfileDto(userEntity, userEntity.getEmailHash());
        util.setViewsData(currentUser.getUuidId(), currentUser, newUser);
        userCacheService.evictProfileCache(userEntity.getUuidId());
        applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(userEntity.getId()));

        return new ServerResponse<UserProfileDto>().setPayload(newUser).setStatus(Status.SUCCESS);

    }

    @Override
    @Transactional
    public ServerResponse<UserProfileDto> updateUserData(ProfileFieldDto dto, User currentUser) {

        String data = utilService.sanitizeProfileFieldText(dto.getContent());

        try {

            log.info("Иду за пользователем в базу. ID: {}", currentUser.getId());
            User user = userRepository.findByUuidId(currentUser.getUuidId())
                    .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с UUID " + currentUser.getUuidId()));

            log.debug("Пользователя получил.");

            String key = FIELDS_MODERATION_STATS + user.getUuidId();
            userCacheService.deleteByKeyFromRedisTemplate(key);

            String snakeName = UserField.fromCamelName(dto.getField()).getSnakeName();
            moderationService.moderate(user.getId(), snakeName, data);

            util.updField(dto.getField(), data, user);

            log.debug("Хочу смапить пользователя на UserProfileDto");
            UserProfileDto newUser = userMapper.buildUserProfileDto(user, user.getEmailHash());
            util.setViewsData(currentUser.getUuidId(), currentUser, newUser);
            log.debug("УСПЕШНО! UserProfileDto создал. Возвращаю");

            userCacheService.evictProfileCache(user.getUuidId());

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
    public ServerResponse<Void> softDelete(User currentUser, String password) {

        User user = userRepository.findByUuidId(currentUser.getUuidId()).orElseThrow(UserNotFoundException::new);

        boolean passwordCorrect = passwordEncoder.matches(password, user.getPasswordHash());
        if (!passwordCorrect) {

            throw new PasswordNotCorrectException();
        }

        userCacheService.evictProfileCache(user.getUuidId());
        user
                .setDeletedAt(Instant.now())
                .setDeletionReason(DeletionReason.USER_REQUEST)
                .setDeletedBy(user);

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

}