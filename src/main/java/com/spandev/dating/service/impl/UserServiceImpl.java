package com.spandev.dating.service.impl;

import com.spandev.dating.adminService.iface.TextModerationService;
import com.spandev.dating.dto.BlackLIstDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.*;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.SoundNotificationSettings;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.*;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.common.ActionNotAllowedException;
import com.spandev.dating.exception.common.EntityNotFoundException;
import com.spandev.dating.exception.common.TextLengthException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.repository.SoundNotificationSettingsRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.BlackListService;
import com.spandev.dating.service.iface.FavoriteService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.util.UserUtil;
import com.spandev.dating.service.util.UtilService;
import com.spandev.dating.validator.iface.CityValidator;
import com.spandev.dating.validator.iface.PersonalDataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.RedisKey.FIELDS_MODERATION_STATS;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final PersonalDataValidator personalDataValidator;

    private final CityValidator cityValidator;

    private final CityRepository cityRepository;

    private final UtilService utilService;

    private final UserCacheService userCacheService;

    private final ApplicationEventPublisher eventPublisher;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RecoveryStatusCache recoveryStatusCache;

    private final TextModerationService moderationService;

    private final BlackListService blackListService;

    private final FavoriteService favoriteService;

    private final UserUtil util;

    private final SoundNotificationSettingsRepository soundRepository;

    public static final int MAX_FIELD_LENGTH = 500;

    @Value("${permitted.languages.count}")
    private int permittedLangCnt;

    @Value("${permitted.interests.count}")
    private int permittedInterestsCnt;

    @Value("${permitted.professions.count}")
    private int permittedProfessionsCnt;

    @Value("${app.founder-uuid}")
    private UUID founderUuid;

    @Override
    public ResponseEntity<ServerResponse<UserProfileDto>> buildUserProfileDtoForFounder(UUID profileOwnerUuid, User currentUser) {

        HttpStatus status = HttpStatus.OK;
        ServerResponse<UserProfileDto> resultDto = new ServerResponse<UserProfileDto>().setStatus(Status.SUCCESS);
        UserProfileDto userProfileDto = util.getUserProfileDto(profileOwnerUuid, currentUser);
        util.userNotBlockedMeFlow(currentUser, userProfileDto, profileOwnerUuid, resultDto);

        return new ResponseEntity<>(resultDto, status);
    }

    @Override
    public ResponseEntity<ServerResponse<UserProfileDto>> buildUserProfileDto(UUID profileOwnerUuid, User currentUser) {

        HttpStatus status = HttpStatus.OK;
        ServerResponse<UserProfileDto> resultDto = new ServerResponse<UserProfileDto>().setStatus(Status.SUCCESS);

        log.info("Построение профиля пользователя: {}, запросил: {}", profileOwnerUuid, currentUser.getUuidId());

        UserProfileDto userProfileDto = util.getUserProfileDto(profileOwnerUuid, currentUser);
        if (profileOwnerUuid.equals(currentUser.getUuidId())) {

            int favoriteCnt = util.getFavoriteCnt(currentUser);
            userProfileDto
                    .setFavoriteCnt(favoriteCnt);
        } else {

            userProfileDto
                    .setNewViews(null)
                    .setTotalViews(null);
        }

        // если у текущего пользовтеля рост не указан, то скрываем рост в профиле, куда он заходит (если рост есть)
        if (userProfileDto.getHeight() != null && currentUser.getHeight() == null) {

            userProfileDto.setHeight(9999);
        }

        BlackLIstDto bl = blackListService.isInBlackList(currentUser, profileOwnerUuid);

        if (!bl.isHeBlockedMe()) {

            util.userNotBlockedMeFlow(currentUser, userProfileDto, profileOwnerUuid, resultDto);
        } else {

            resultDto.setPayload(new UserProfileDto().setUuid(profileOwnerUuid));
        }

        if(founderUuid.equals(profileOwnerUuid)){

            sanitizeData(userProfileDto);
        }

        return new ResponseEntity<>(resultDto, status);
    }

    private void sanitizeData(UserProfileDto userProfileDto){

        userProfileDto
                .setAge(0)
                .setGoal(0);
    }

    @Override
    public ResponseEntity<ServerResponse<UserProfileDto>> buildUserProfileDto(UUID profileOwnerUuid) {

        HttpStatus status = HttpStatus.OK;
        ServerResponse<UserProfileDto> resultDto = new ServerResponse<UserProfileDto>().setStatus(Status.SUCCESS);

        UserProfileDto userProfileDto = util.getUserProfileDto(profileOwnerUuid, null);
        util.hideFieldsIfNotMyProfile(userProfileDto);
        Long lastSeenTimestamp = util.getLastSeenTimestamp(profileOwnerUuid);
        String lastActive = util.calculateOnlineStatus(lastSeenTimestamp);
        userProfileDto.setLastActive(lastActive).setHeight(null);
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

            // если пользователь неверифицирован, то не надо его класть/обновлять в ES
            // неверифицированный не должен быть в результатах выдачи
            if (userEntity.getVerified()) {

                eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(userEntity.getId()));
            }

            UserProfileDto userDto = userMapper.buildUserProfileDto(userEntity);
            util.setViewsData(currentUser.getUuidId(), currentUser, userDto);
            userDto.setFavoriteCnt(favoriteService.getFavoriteCnt(currentUser));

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

        // если пользователь неверифицирован, то не надо его класть/обновлять в ES
        // неверифицированный не должен быть в результатах выдачи
        if (user.getVerified()) {

            eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
        }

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

        // если пользователь неверифицирован, то не надо его класть/обновлять в ES
        // неверифицированный не должен быть в результатах выдачи
        if (user.getVerified()) {

            eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
        }
    }

    @Override
    @Transactional
    public ServerResponse<UserProfileDto> updateMainData(UserProfileDto dto, User currentUser) {

        validateListsCnt(dto);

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
                .setHeight(dto.getHeight())
                .setGoal(Goal.fromId(dto.getGoal()))
                .setSmoking(Smoking.fromId(dto.getSmoking()))
                .setAlcohol(Alcohol.fromId(dto.getAlcohol()))
                .setPets(Pets.fromId(dto.getPets()))
                .setProfessions(userProfessions)
                .setInterests(userInterests)
                .setLanguages(userLanguages);

        UserProfileDto newUser = userMapper.buildUserProfileDto(userEntity);
        util.setViewsData(currentUser.getUuidId(), currentUser, newUser);
        userCacheService.evictProfileCache(userEntity.getUuidId());

        // если пользователь неверифицирован, то не надо его класть/обновлять в ES
        // неверифицированный не должен быть в результатах выдачи
        if (userEntity.getVerified()) {

            eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(userEntity.getId()));
        }

        return new ServerResponse<UserProfileDto>().setPayload(newUser).setStatus(Status.SUCCESS);

    }

    private void validateListsCnt(UserProfileDto dto) {

        if (dto.getLanguages().size() > permittedLangCnt) {

            log.warn("User has {} languages. Permitted {}", dto.getLanguages().size(), permittedLangCnt);
            throw new IllegalStateException("User has invalid count of languages. " + dto.getLanguages().size());
        }
        if (dto.getInterests().size() > permittedInterestsCnt) {

            log.warn("User has {} interests. Permitted {}", dto.getInterests().size(), permittedLangCnt);
            throw new IllegalStateException("User has invalid count of interests. " + dto.getInterests().size());
        }
        if (dto.getProfessions().size() > permittedProfessionsCnt) {

            log.warn("User has {} professions. Permitted {}", dto.getProfessions().size(), permittedLangCnt);
            throw new IllegalStateException("User has invalid count of professions. " + dto.getProfessions().size());
        }
    }

    @Override
    @Transactional
    public ServerResponse<UserProfileDto> updateUserData(ProfileFieldDto dto, User currentUser) {

        if (dto.getContent() != null && dto.getContent().length() > MAX_FIELD_LENGTH) {

            log.warn("Длина поля '{}' превышает допустимый максимум: {} > {}",
                    dto.getField(), dto.getContent().length(), MAX_FIELD_LENGTH);

            throw new TextLengthException("Длина поля превышает допустимый максимум");
        }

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
            UserProfileDto newUser = userMapper.buildUserProfileDto(user);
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
    public void updNotificationPolicies(User currentUser, NotificationPoliciesDto dto) {

        if (!Objects.equals(AccessType.APP_USER, currentUser.getAccessType())) {

            log.warn("Wrong access type. Access denied. User UUID: {}", currentUser.getUuidId());
            throw new ActionNotAllowedException();
        }

        SoundNotificationSettings settings = soundRepository.findByUserUuid(currentUser.getUuidId())
                .orElseThrow(EntityNotFoundException::new);

        if (dto.getNotifyMessages() != null) {

            settings.setNotifyChatMessages(dto.getNotifyMessages());
        }
        if (dto.getNotifyGuests() != null) {

            settings.setNotifyGuests(dto.getNotifyGuests());
        }
        if (dto.getNotifyGifts() != null) {

            settings.setNotifyGifts(dto.getNotifyGifts());
        }
        if (dto.getNotifySupport() != null) {

            settings.setNotifySupport(dto.getNotifySupport());
        }
        if (dto.getNotifySystem() != null) {

            settings.setNotifySystem(dto.getNotifySystem());
        }

        userCacheService.evictSoundSettingsCache(currentUser.getUuidId());
    }
}