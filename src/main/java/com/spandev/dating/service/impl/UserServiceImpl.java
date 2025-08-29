package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserEntityDto;
import com.spandev.dating.dto.user.UserGalleryDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.dto.user.UserUpdDto;
import com.spandev.dating.entity.AutoPortrait;
import com.spandev.dating.entity.Range;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.repository.AutoPortraitRepository;
import com.spandev.dating.repository.RangeRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final RangeRepository rangeRepository;

    private final UserMapper userMapper;

    private final AutoPortraitRepository autoPortraitRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByLogin(String uName) {

        log.info("findByLogin Хочу получить пользователя по логину {}", uName);

        Optional<User> mbUser = userRepository.findByLogin(uName);

        String logMsg =
                mbUser.map(user -> "УСПЕШНО! Пользователя получил. ID: " + user.getId())
                        .orElseGet(() -> "ОШИБКА! Не могу найти пользователя с логином " + uName);

        log.info(logMsg);

        return mbUser;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {

        log.info("Хочу получить пользователя по email {}", email);

        Optional<User> mbUser = userRepository.findByEmail(email);

        String logMsg =
                mbUser.map(user -> "УСПЕШНО! Пользователя получил. ID: " + user.getId())
                        .orElseGet(() -> "ОШИБКА! Не могу найти пользователя с email " + email);

        log.info(logMsg);

        return mbUser;
    }

    @Override
    public UserEntityDto buildUserEntityDto(String login) {

        Optional<User> mbUser = findByLogin(login);

        UserEntityDto dto = new UserEntityDto();

        if (mbUser.isPresent()) {

            dto = userMapper.userToEntityDto(mbUser.get());
            dto.setUserId(mbUser.get().getId());

            return dto;
        }

        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserGalleryDto> buildGalleryUsersList() {

        List<Range> ranges = rangeRepository.findAllByOrderByIdDesc();

        List<UserGalleryDto> users = new ArrayList<>();

        for (Range r : ranges) {

            UserGalleryDto dto = userMapper.userToUserGalleryDto(r.getUser());
            users.add(dto);
        }

        return users;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updLastActive(Long userId) {

        User user = userRepository.findById(userId).orElseThrow();

        user.setLastActive(LocalDateTime.now());
    }

    @Override
    @Transactional
    public UserProfileDto updateUser(UserUpdDto userUpdDto, String currentUserLogin) {

        User user = getUser(userUpdDto.getLogin());

        Range range = rangeRepository.findByUser(user);

        userMapper.updateUserFromDto(userUpdDto, user);
        userMapper.updateRangeFromDto(userUpdDto, range);

        AutoPortrait portrait = autoPortraitRepository.findByUser(user);

        return userMapper.buildUserProfileDto(user, portrait, currentUserLogin);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileDto buildUserProfileDto(String login, String currentUserLogin) {

        User user = getUser(login);
        AutoPortrait portrait = autoPortraitRepository.findByUser(user);

        return userMapper.buildUserProfileDto(user, portrait, currentUserLogin);
    }

    private User getUser(String login) {

        log.info("Хочу получить пользователя по login: {}", login);

        User user =
                userRepository
                        .findByLogin(login)
                        .orElseThrow(() -> new NoSuchElementException("Не могу найти пользователя с login " + login));

        log.info("УСПЕШНО! Пользователя получил. Email: {}, login: {}", user.getEmail(), user.getLogin());

        return user;
    }

}
