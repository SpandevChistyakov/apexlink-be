package com.spandev.dating.service.impl;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.user.UserEntityDto;
import com.spandev.dating.dto.user.UserGalleryDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.dto.user.UserUpdDto;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.PortraitMapper;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.repository.AutoPortraitRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final AutoPortraitRepository autoPortraitRepository;

    private final PortraitMapper portraitMapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByLogin(String login) {

        log.info("Поиск пользователя по логину: {}", login);

        Optional<User> user = userRepository.findByLogin(login);

        log.info(user.isPresent()
                        ? "Найден пользователь с ID: {}"
                        : "Пользователь с логином {} не найден",
                user.map(User::getId).orElse(null), login);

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
    public UserEntityDto buildUserEntityDto(String login) {

        log.info("Создание UserEntityDto для пользователя: {}", login);

        return findByLogin(login)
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
    public UserProfileDto buildUserProfileDto(String login, String currentUserLogin) {

        log.info("Построение профиля пользователя: {}, запросил: {}", login, currentUserLogin);

        User user = getUser(login);
        AutoPortrait portrait = autoPortraitRepository.findByUser(user);
        PortraitDto dto = portraitMapper.portraitToDto(portrait);

        return userMapper.buildUserProfileDto(user, dto, currentUserLogin);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserEntity(String login) {

        return getUser(login);
    }

    /**
     * Получение пользователя с обработкой исключений
     */
    private User getUser(String login) {

        log.debug("Получение пользователя по логину: {}", login);

        return userRepository.findByLogin(login)
                .orElseThrow(() -> {
                    log.error("Пользователь с логином {} не найден", login);
                    return new NoSuchElementException("Не могу найти пользователя с login " + login);
                });
    }
}