package com.spandev.dating.service.impl;

import com.spandev.dating.dto.UserEntityDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.UserMapper;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByLogin(String uName) {

        log.info("findByLogin Хочу получить пользователя по логину {}", uName);

        Optional<User> mbUser = repository.findByLogin(uName);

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

        Optional<User> mbUser = repository.findByEmail(email);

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

            dto = UserMapper.INSTANCE.userToEntityDto(mbUser.get());
            dto.setUserId(mbUser.get().getId());

            return dto;
        }

        return null;
    }

}
