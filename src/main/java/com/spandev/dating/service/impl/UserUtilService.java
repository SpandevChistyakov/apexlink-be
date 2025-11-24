package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.*;
import com.spandev.dating.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Collections;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserUtilService {

    private final UserMapper mapper;

    public User buildUser(UserRegDto dto) {

        log.info("Хочу создать объект User. Email: {}", dto.getEmail());

        User user = mapper.dtoToUser(dto);
        String sign = getZodiacSign(dto.getBirthDate());
        ZodiacSign zodiacSign = ZodiacSign.fromName(sign);

        user
                .setUuidId(dto.getUuidId())
                .setPass(user.getPass())
                .setActive(true)
                .setLastActive(System.currentTimeMillis() / 1000)
                .setPartnerAgeFrom(18)
                .setPartnerAgeTo(99)
                .setPremium(LocalDateTime.now())
                .setVip(LocalDateTime.now())
                .setVerified(false)
                .setAvatar("default")
                .setZodiac(zodiacSign)
                .setAlcohol(Alcohol.fromId(9999))
                .setAuto(Auto.fromId(9999))
                .setBodyFeatures(Collections.singletonList(BodyFeatures.fromId(9999)))
                .setBodyType(BodyType.fromId(9999))
                .setChildren(Children.fromId(9999))
                .setEducation(Education.fromId(9999))
                .setEyes(Eyes.fromId(9999))
                .setHair(Hair.fromId(9999))
                .setHouse(House.fromId(9999))
                .setInterests(Collections.singletonList(Interests.fromId(9999)))
                .setLanguages(Collections.singletonList(Languages.fromId(9999)))
                .setPets(Pets.fromId(9999))
                .setProfessions(Collections.singletonList(Professions.fromId(9999)))
                .setRelations(Relations.fromId(9999))
                .setSmoking(Smoking.fromId(9999))
                .setSports(Collections.singletonList(Sports.fromId(9999)))
                .setWealth(Wealth.fromId(9999))
                .setCreatedAt(LocalDateTime.now());

        log.info("УСПЕШНО! Пользователя создал");

        return user;
    }

    public String getZodiacSign(LocalDate date) {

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
    private boolean mailDoesNotExist(String mail) {

        return true;
    }
}
