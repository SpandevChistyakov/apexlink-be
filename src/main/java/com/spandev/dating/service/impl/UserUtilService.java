package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserUtilService {

    private final UserMapper mapper;

    private final PasswordEncoder encoder;

    User buildUser(UserRegDto dto) {

        log.info("Хочу создать объект User. Email: {}", dto.getEmail());

        User user = mapper.dtoToUser(dto);

        user
                .setPass(user.getPass())
                .setActive(true)
                .setLastActive(LocalDateTime.now())
                .setCreatedAt(LocalDateTime.now());

        log.info("УСПЕШНО! Пользователя создал");

        return user;
    }

    @Transactional(readOnly = true)
    private boolean loginDoesNotExist(String login) {

        return true;
    }

    @Transactional(readOnly = true)
    private boolean mailDoesNotExist(String mail) {

        return true;
    }
}
