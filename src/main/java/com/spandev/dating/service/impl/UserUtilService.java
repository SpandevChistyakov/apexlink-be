package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserUtilService {

    private final UserMapper mapper;

    public User buildUser(UserRegDto dto) {

        log.info("Хочу создать объект User. Email: {}", dto.getEmail());

        User user = mapper.dtoToUser(dto);

        user
                .setUuidId(dto.getUuidId())
                .setPass(user.getPass())
                .setActive(true)
                .setLastActive(System.currentTimeMillis() / 1000)
                .setPremium(LocalDateTime.now())
                .setVip(LocalDateTime.now())
                .setVerified(false)
                .setAvatar("default")
                .setZodiac(getZodiacSign(LocalDate.parse(dto.getBirthDate())))
                .setCreatedAt(LocalDateTime.now());

        log.info("УСПЕШНО! Пользователя создал");

        return user;
    }

    private String getZodiacSign(LocalDate date) {

        int day = date.getDayOfMonth();
        Month month = date.getMonth();

        return switch (month) {
            case JANUARY -> (day <= 20) ? "Козерог" : "Водолей";
            case FEBRUARY -> (day <= 19) ? "Водолей" : "Рыбы";
            case MARCH -> (day <= 20) ? "Рыбы" : "Овен";
            case APRIL -> (day <= 20) ? "Овен" : "Телец";
            case MAY -> (day <= 21) ? "Телец" : "Близнецы";
            case JUNE -> (day <= 21) ? "Близнецы" : "Рак";
            case JULY -> (day <= 22) ? "Рак" : "Лев";
            case AUGUST -> (day <= 23) ? "Лев" : "Дева";
            case SEPTEMBER -> (day <= 23) ? "Дева" : "Весы";
            case OCTOBER -> (day <= 23) ? "Весы" : "Скорпион";
            case NOVEMBER -> (day <= 22) ? "Скорпион" : "Стрелец";
            case DECEMBER -> (day <= 21) ? "Стрелец" : "Козерог";
        };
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
