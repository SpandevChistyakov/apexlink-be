package com.spandev.dating.service.impl;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.user.UserEntityDto;
import com.spandev.dating.dto.user.UserGalleryDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.dto.user.UserUpdDto;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.City;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.CityMapper;
import com.spandev.dating.mapper.PortraitMapper;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.repository.AutoPortraitRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final AutoPortraitRepository autoPortraitRepository;

    private final PortraitMapper portraitMapper;

    private final CityMapper cityMapper;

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

    @Override
    @Transactional(readOnly = true)
    public UserEntityDto buildUserEntityDto(UUID uuid) {

        log.info("Создание UserEntityDto для пользователя: {}", uuid);

        return findByUuidId(uuid)
                .map(user -> {
                    UserEntityDto dto = userMapper.userToEntityDto(user);
                    dto.setUserId(user.getId());
                    return dto;
                })
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserGalleryDto> buildGalleryUsersList() {

        log.info("Построение галереи пользователей");

        return List.of(new UserGalleryDto());
    }

    @Override
    @Transactional
    public UserProfileDto updateUser(UserUpdDto userUpdDto, String currentUserLogin) {

        log.info("Обновление данных пользователя: {}, инициатор: {}",
                userUpdDto.getLogin(), currentUserLogin);

//        User user = getUser(userUpdDto.getLogin());
//        Range range = rangeRepository.findByUser(user);
//        AutoPortrait portrait = autoPortraitRepository.findByUser(user);
//
//        userMapper.updateUserFromDto(userUpdDto, user);
//        userMapper.updateRangeFromDto(userUpdDto, range);
//
//        log.info("Данные пользователя {} успешно обновлены", userUpdDto.getLogin());
//
//        return userMapper.buildUserProfileDto(user, portrait, currentUserLogin);
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileDto buildUserProfileDto(UUID uuid, String currentUserEmail) {

        log.info("Построение профиля пользователя: {}, запросил: {}", uuid, currentUserEmail);

        User user = getUser(uuid);
        AutoPortrait portrait = autoPortraitRepository.findByUser(user);
        PortraitDto dto = portraitMapper.portraitToDto(portrait);
        UserProfileDto userProfileDto = userMapper.buildUserProfileDto(user, dto, currentUserEmail);
        List<CityDto> cityDtoList = buildCityDtoList(user);
        CityDto mainCity = cityMapper.cityToCityDto(user.getMainCity());
        userProfileDto.setSecondaryCities(cityDtoList).setMainCity(mainCity);

        return userProfileDto;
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
    @Transactional(readOnly = true)
    public User getUserEntity(UUID uuid) {

        return getUser(uuid);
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