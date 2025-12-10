package com.spandev.dating.service.impl;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.*;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.*;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.UserNotFoundException;
import com.spandev.dating.mapper.CityMapper;
import com.spandev.dating.mapper.PortraitMapper;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.repository.AutoPortraitRepository;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.UtilService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.validator.iface.CityValidator;
import com.spandev.dating.validator.iface.PersonalDataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final AutoPortraitRepository autoPortraitRepository;

    private final PortraitMapper portraitMapper;

    private final CityMapper cityMapper;

    private final PersonalDataValidator personalDataValidator;

    private final CityValidator cityValidator;

    private final CityRepository cityRepository;

    private final UserUtilService userUtilService;

    private final UtilService utilService;

    private final ApplicationEventPublisher applicationEventPublisher;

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

        Optional<User> user = userRepository.findByEmail(email);

        log.info(user.isPresent()
                        ? "Найден пользователь с ID: {}"
                        : "Пользователь с email {} не найден",
                user.map(User::getId).orElse(null), email);

        return user;
    }

//    @Override
//    @Transactional(readOnly = true)
//    public UserEntityDto buildUserEntityDto(UUID uuid) {
//
//        log.info("Создание UserEntityDto для пользователя: {}", uuid);
//
//        return findByUuidId(uuid)
//                .map(user -> {
//                    UserEntityDto dto = userMapper.userToEntityDto(user);
//                    dto.setUserId(user.getId());
//                    return dto;
//                })
//                .orElse(null);
//    }

//    @Override
//    @Transactional(readOnly = true)
//    public List<UserGalleryDto> buildGalleryUsersList() {
//
//        log.info("Построение галереи пользователей");
//
//        return List.of(new UserGalleryDto());
//    }

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<UserProfileDto> buildUserProfileDto(UUID uuid, String currentUserEmail) {

        ServerResponse<UserProfileDto> resultDto = new ServerResponse<UserProfileDto>().setStatus(Status.SUCCESS);

        try {
            log.info("Построение профиля пользователя: {}, запросил: {}", uuid, currentUserEmail);

            User user = getUser(uuid);
            AutoPortrait portrait = autoPortraitRepository.findByUser(user);
            PortraitDto dto = portraitMapper.toDto(portrait);
            UserProfileDto userProfileDto = userMapper.buildUserProfileDto(user, dto, currentUserEmail);
            List<CityDto> cityDtoList = buildCityDtoList(user);
            CityDto mainCity = cityMapper.cityToCityDto(user.getMainCity());
            userProfileDto.setSecondaryCities(cityDtoList).setMainCity(mainCity);
            resultDto.setPayload(userProfileDto);
        } catch (Exception e) {

            log.error("ОШИБКА! {}", e.getMessage());
            resultDto.setStatus(Status.INTERNAL_SERVER_ERROR);
        }

        return resultDto;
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
    @Transactional
    public Status updatePersonalData(PersonalDataDto dto, User currentUser) {

        try {
            List<Long> cityIds = new ArrayList<>();
            if (dto.getSecondaryCities() != null && !dto.getSecondaryCities().isEmpty()) {
                cityIds = dto.getSecondaryCities().stream().map(City::getId).toList();
            }

            if (!personalDataValidator.validatePersonalData(dto) ||
                    !cityValidator.validateCity(dto.getMainCity().getId()) ||
                    !cityValidator.validateCities(cityIds)) {
                return Status.DATA_VALIDATION_ERROR;
            }

            // Загружаем User вместе с secondaryCities
            User userEntity = userRepository.findByIdWithSecondaryCities(currentUser.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Очищаем существующую коллекцию
            userEntity.getSecondaryCities().clear();

            // Если есть новые города, загружаем их из базы
            if (dto.getSecondaryCities() != null && !dto.getSecondaryCities().isEmpty()) {
                List<Long> ids = dto.getSecondaryCities().stream()
                        .map(City::getId)
                        .collect(Collectors.toList());
                List<City> managedCities = cityRepository.findAllById(ids);
                userEntity.getSecondaryCities().addAll(managedCities);
            }

            City mainCity = cityRepository.findById(dto.getMainCity().getId()).orElseThrow();
            userEntity.setName(dto.getName())
                    .setBirthDate(dto.getBirthDate())
                    .setMainCity(mainCity); // Убедитесь, что mainCity тоже управляемый entity

            String zodiacName = userUtilService.getZodiacSign(dto.getBirthDate());
            userEntity.setZodiac(ZodiacSign.fromName(zodiacName));

            //userRepository.save(userEntity); // Явное сохранение не обязательно в @Transactional, но для ясности
            applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(userEntity.getId()));

            return Status.SUCCESS;
        } catch (Exception e) {
            // Логируем ошибку для диагностики
            log.error("Error updating personal data", e);
            return Status.INTERNAL_SERVER_ERROR;
        }
    }

    @Override
    @Transactional
    public Status updateUserProfileStatus(String status, User currentUser) {

        boolean statusValid = personalDataValidator.validateProfileStatus(status);

        if (statusValid) {
            User user = userRepository.findById(currentUser.getId()).orElseThrow();
            user.setStatus(status);
            return Status.SUCCESS;
        }

        return Status.INTERNAL_SERVER_ERROR;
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

        List<BodyFeatures> userBodyFeatures = new ArrayList<>();
        for (int feature : dto.getBodyFeatures()) {
            userBodyFeatures.add(BodyFeatures.fromId(feature));
        }

        List<Sports> userSports = new ArrayList<>();
        for (int sport : dto.getSports()) {
            userSports.add(Sports.fromId(sport));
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
                .setBodyType(BodyType.fromId(dto.getBodyType()))
                .setHeight(dto.getHeight())
                .setWeight(dto.getWeight())
                .setEyes(Eyes.fromId(dto.getEyes()))
                .setHair(Hair.fromId(dto.getHair()))
                .setBodyFeatures(userBodyFeatures)
                .setSports(userSports)
                .setSmoking(Smoking.fromId(dto.getSmoking()))
                .setAlcohol(Alcohol.fromId(dto.getAlcohol()))
                .setHouse(House.fromId(dto.getHouse()))
                .setAuto(Auto.fromId(dto.getAuto()))
                .setPets(Pets.fromId(dto.getPets()))
                .setEducation(Education.fromId(dto.getEducation()))
                .setProfessions(userProfessions)
                .setWealth(Wealth.fromId(dto.getWealth()))
                .setInterests(userInterests)
                .setLanguages(userLanguages);

        UserProfileDto newUser = userMapper.buildUserProfileDto(userEntity, null, userEntity.getEmail());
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
            UserProfileDto newUser = userMapper.buildUserProfileDto(userEntity, null, userEntity.getEmail());
            log.debug("УСПЕШНО! UserProfileDto создал. Возвращаю");

            return new ServerResponse<UserProfileDto>().setPayload(newUser).setStatus(Status.SUCCESS);
        } catch (UserNotFoundException e) {

            log.error("Не нашел пользователя с ID {}, {}", currentUser.getId(), e.getMessage());
            return new ServerResponse<UserProfileDto>().setStatus(Status.USER_NOT_FOUND);
        } catch (Exception e) {

            log.error("ОШИБКА. {}", e.getMessage());
            return new ServerResponse<UserProfileDto>().setStatus(Status.INTERNAL_SERVER_ERROR);
        }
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

    /**
     * Получение пользователя с обработкой исключений
     */
    private User getUser(UUID uuid) {

        log.debug("Получение пользователя по UUID: {}", uuid);

        return userRepository.findByUuidId(uuid)
                .orElseThrow(() -> {
                    log.error("Пользователь с UUID {} не найден", uuid);
                    return new NoSuchElementException("Не могу найти пользователя с UUID " + uuid);
                });
    }

}